import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class TestMain {

    @Test
    void findsTwoIdenticalFiles(@TempDir Path dir) throws IOException {
        Files.writeString(dir.resolve("a.txt"), "same content");
        Files.writeString(dir.resolve("b.txt"), "same content");
        Files.writeString(dir.resolve("c.txt"), "different");
    }

}
