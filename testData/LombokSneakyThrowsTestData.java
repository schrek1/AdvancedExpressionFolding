package data;

import <fold text='...' expand='false'>java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;</fold>

public class LombokSneakyThrowsTestData {

    private String json = "{}";

   <fold text=' @SneakyThrows(IOException.class) ' expand='true'> </fold>void save(Path file) <fold text='{...}' expand='true'>{
        <fold text='' expand='true'>try </fold><fold text='' expand='true'><fold text='{...}' expand='true'>{</fold><fold text='' expand='true'>
            </fold>Files.writeString(file, json);<fold text='' expand='true'>
        </fold><fold text='' expand='true'>}</fold></fold><fold text='' expand='true'> catch (IOException e) <fold text='{...}' expand='true'>{
            throw new RuntimeException(e);
        }</fold></fold>
    }</fold>

   <fold text=' @SneakyThrows(IOException.class) ' expand='true'> </fold>public String load(Path file) <fold text='{...}' expand='true'>{
        <fold text='' expand='true'>try </fold><fold text='' expand='true'><fold text='{...}' expand='true'>{</fold><fold text='' expand='true'>
            </fold>String content = Files.readString(file);
        <fold text='' expand='true'>    </fold>if (content.isBlank()) <fold text='{...}' expand='true'>{
            <fold text='' expand='true'>    </fold>return json;
        <fold text='' expand='true'>    </fold>}</fold>
        <fold text='' expand='true'>    </fold>return content;<fold text='' expand='true'>
        </fold><fold text='' expand='true'>}</fold></fold><fold text='' expand='true'> catch (IOException e) <fold text='{...}' expand='true'>{
            throw new IllegalStateException(e);
        }</fold></fold>
    }</fold>

   <fold text=' @SneakyThrows({IOException.class, SecurityException.class}) ' expand='true'> </fold>public void copy(Path from, Path to) <fold text='{...}' expand='true'>{
        <fold text='' expand='true'>try </fold><fold text='' expand='true'><fold text='{...}' expand='true'>{</fold><fold text='' expand='true'>
            </fold>Files.copy(from, to);<fold text='' expand='true'>
        </fold><fold text='' expand='true'>}</fold></fold><fold text='' expand='true'> catch (IOException | SecurityException e) <fold text='{...}' expand='true'>{
            throw new RuntimeException(e);
        }</fold></fold>
    }</fold>

   <fold text=' @SneakyThrows(IOException.class) ' expand='true'> </fold>public void delete(Path file) <fold text='{...}' expand='true'>{
        <fold text='' expand='true'>try </fold><fold text='' expand='true'><fold text='{...}' expand='true'>{</fold><fold text='' expand='true'>
            </fold>Files.delete(file);<fold text='' expand='true'>
        </fold><fold text='' expand='true'>}</fold></fold><fold text='' expand='true'> catch (IOException e) <fold text='{...}' expand='true'>{
            throw new UncheckedIOException(e);
        }</fold></fold>
    }</fold>

    public void notWholeBody(Path file) <fold text='{...}' expand='true'>{
        System.out.println(file);
        try <fold text='{...}' expand='true'>{
            Files.delete(file);
        }</fold> catch (IOException e) <fold text='{...}' expand='true'>{
            throw new RuntimeException(e);
        }</fold>
    }</fold>

    public void wrapsAnotherException(Path file) <fold text='{...}' expand='true'>{
        try <fold text='{...}' expand='true'>{
            Files.delete(file);
        }</fold> catch (IOException e) <fold text='{...}' expand='true'>{
            throw new UncheckedIOException(new IOException(e));
        }</fold>
    }</fold>

    public void catchWithMessage(Path file) <fold text='{...}' expand='true'>{
        try <fold text='{...}' expand='true'>{
            Files.delete(file);
        }</fold> catch (IOException e) <fold text='{...}' expand='true'>{
            throw new RuntimeException("Cannot delete " + file, e);
        }</fold>
    }</fold>

    public void catchThatLogs(Path file) <fold text='{...}' expand='true'>{
        try <fold text='{...}' expand='true'>{
            Files.delete(file);
        }</fold> catch (IOException e) <fold text='{...}' expand='true'>{
            System.err.println(e.getMessage());
            throw new RuntimeException(e);
        }</fold>
    }</fold>

    public void withFinally(Path file) <fold text='{...}' expand='true'>{
        try <fold text='{...}' expand='true'>{
            Files.delete(file);
        }</fold> catch (IOException e) <fold text='{...}' expand='true'>{
            throw new RuntimeException(e);
        }</fold> finally <fold text='{...}' expand='true'>{
            System.out.println("done");
        }</fold>
    }</fold>

    public void withResources(Path file) <fold text='{...}' expand='true'>{
        try (var lines = Files.lines(file)) <fold text='{...}' expand='true'>{
            lines.forEach(System.out::println);
        }</fold> catch (IOException e) <fold text='{...}' expand='true'>{
            throw new RuntimeException(e);
        }</fold>
    }</fold>

    public void twoCatches(Path file) <fold text='{...}' expand='true'>{
        try <fold text='{...}' expand='true'>{
            Files.delete(file);
            Thread.sleep(10);
        }</fold> catch (IOException e) <fold text='{...}' expand='true'>{
            throw new RuntimeException(e);
        }</fold> catch (InterruptedException e) <fold text='{...}' expand='true'>{
            throw new RuntimeException(e);
        }</fold>
    }</fold>
}
