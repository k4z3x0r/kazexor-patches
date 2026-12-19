import app.morphe.patcher.patch.PatchBundleSignature;
import java.nio.file.Files;
import java.nio.file.Path;

/** Chỉ đối chiếu khóa công khai với kết quả xác minh của Morphe. */
public final class VerifySigned {
    public static void main(String[] args) throws Exception {
        String expected = Files.readString(Path.of("morphe-signing.pub")).trim();
        String signer = PatchBundleSignature.INSTANCE.verify(Path.of(args[0]).toFile());
        if (expected.isEmpty() || !expected.equals(signer)) {
            throw new IllegalStateException("Unexpected bundle signer");
        }
    }
}
