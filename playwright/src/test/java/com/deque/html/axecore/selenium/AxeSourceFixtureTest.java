package com.deque.html.axecore.selenium;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class AxeSourceFixtureTest {
  @Rule public TemporaryFolder temporaryFolder = new TemporaryFolder();

  @Test
  public void writesAndRestoresUtf8Source() throws Exception {
    Path path = temporaryFolder.newFile("axe.min.js").toPath();
    byte[] original = "// original æ".getBytes(StandardCharsets.UTF_8);
    Files.write(path, original);
    AxeSourceFixture fixture = new AxeSourceFixture(path);

    fixture.write("é");
    fixture.append("漢");
    assertEquals("é漢", new String(Files.readAllBytes(path), StandardCharsets.UTF_8));
    fixture.restore();
    fixture.assertPristine();
    assertArrayEquals(original, Files.readAllBytes(path));
  }

  @Test(expected = AssertionError.class)
  public void detectsUnrestoredSource() throws Exception {
    Path path = temporaryFolder.newFile("axe.min.js").toPath();
    AxeSourceFixture fixture = new AxeSourceFixture(path);
    fixture.write("corrupted");
    fixture.assertPristine();
  }
}
