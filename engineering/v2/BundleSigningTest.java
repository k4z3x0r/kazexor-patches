import app.morphe.patcher.patch.PatchBundleSignature;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.HexFormat;
import java.util.concurrent.TimeUnit;

/** Chỉ dùng trong kho tạm của prepare_test.py, không tải hoặc thực thi mã từ gói MPP. */
public final class BundleSigningTest {
    private static final PatchBundleSignature MORPHE = PatchBundleSignature.INSTANCE;

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }

    private static String hash(Path path) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(path)));
    }

    public static void main(String[] args) throws Exception {
        Path cwd = Path.of("").toRealPath();
        Path bundle = Path.of(args[0]).toRealPath();
        require(cwd.getFileName().toString().equals("project") &&
                Files.isDirectory(cwd.resolveSibling("local.git")) &&
                bundle.startsWith(cwd.resolve("patches/build/libs")) &&
                System.getenv("MORPHE_SIGNING_KEY") == null &&
                !Files.exists(cwd.resolve("morphe-signing.key")) &&
                !Files.exists(cwd.resolve("morphe-signing.pub")), "Unexpected test environment");
        require(hash(bundle).equals(args[1]) && MORPHE.verify(bundle.toFile()) == null,
                "Input must be the tested unsigned MPP");
        Path reference = Files.createTempFile(cwd.getParent(), "reference-", ".mpp");
        Files.write(reference, Files.readAllBytes(bundle));
        byte[] random = new byte[32];
        new SecureRandom().nextBytes(random);
        String ephemeral = Base64.getEncoder().encodeToString(random);
        Arrays.fill(random, (byte) 0);
        String expected = MORPHE.sign(reference.toFile(), ephemeral);
        require(expected.equals(MORPHE.verify(reference.toFile())), "Reference signing failed");
        Files.writeString(cwd.resolve("morphe-signing.pub"), expected + "\n");
        ProcessBuilder builder = new ProcessBuilder("sh", "./gradlew", "clean", "buildAndroid",
                ":patches:generatePatchesList", "--offline", "--dependency-verification", "strict",
                "--no-build-cache", "--no-daemon", "--console=plain");
        builder.environment().put("MORPHE_SIGNING_KEY", ephemeral);
        builder.redirectOutput(ProcessBuilder.Redirect.DISCARD);
        builder.redirectError(ProcessBuilder.Redirect.DISCARD);
        Process build = builder.start();
        builder.environment().remove("MORPHE_SIGNING_KEY");
        if (!build.waitFor(420, TimeUnit.SECONDS)) {
            build.descendants().forEach(ProcessHandle::destroyForcibly);
            build.destroyForcibly();
            throw new IOException("Signing test timed out");
        }
        require(build.exitValue() == 0, "Offline signing build failed");
        require(expected.equals(MORPHE.verify(bundle.toFile())), "Wrong signing identity");
        require(Files.mismatch(bundle, reference) == -1, "Signed build differs from signed reference");
        require(!hash(bundle).equals(args[1]), "Signed and unsigned files unexpectedly identical");
        System.out.println("PASS: Morphe plugin and Patcher signed identical tested bytes");
        System.out.println("Ephemeral test MPP SHA-256: " + hash(bundle));
    }
}
