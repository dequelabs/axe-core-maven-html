package com.deque.html.axecore.selenium;

import static org.junit.Assert.assertArrayEquals;

import com.deque.html.axecore.playwright.AxeBuilder;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Objects;

/** Manages the packaged axe script used by the Playwright tests. */
public final class AxeSourceFixture {
  private final Path path;
  private final byte[] original;

  AxeSourceFixture(Path path) throws IOException {
    this.path = path;
    this.original = Files.readAllBytes(path);
  }

  private static URL axeSourceUrl() {
    return Objects.requireNonNull(AxeBuilder.class.getResource("/axe.min.js"));
  }

  private static Path axeSourcePath() throws URISyntaxException {
    return Paths.get(axeSourceUrl().toURI());
  }

  public static AxeSourceFixture capture() throws IOException, URISyntaxException {
    return new AxeSourceFixture(axeSourcePath());
  }

  public String originalText() {
    return new String(original, StandardCharsets.UTF_8);
  }

  public void write(String source) throws IOException {
    Files.write(path, source.getBytes(StandardCharsets.UTF_8));
  }

  public void append(String source) throws IOException {
    Files.write(path, source.getBytes(StandardCharsets.UTF_8), StandardOpenOption.APPEND);
  }

  public void restore() throws IOException {
    Files.write(path, original);
  }

  public void assertPristine() throws IOException {
    assertArrayEquals("Packaged axe.min.js was not restored", original, Files.readAllBytes(path));
  }
}
