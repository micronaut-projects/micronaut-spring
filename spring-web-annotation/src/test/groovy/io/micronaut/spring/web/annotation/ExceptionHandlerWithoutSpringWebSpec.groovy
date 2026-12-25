package io.micronaut.spring.web.annotation

import spock.lang.Specification
import spock.lang.TempDir

import javax.tools.Diagnostic
import javax.tools.DiagnosticCollector
import javax.tools.JavaFileObject
import javax.tools.ToolProvider
import java.nio.file.Path

/**
 * Compiles with the annotation processor, but without micronaut-spring-web on the classpath.
 */
class ExceptionHandlerWithoutSpringWebSpec extends Specification {

    static final String WARNING = 'handles only the first of its exceptions if the application runs without micronaut-spring-web'

    @TempDir
    Path directory

    void "#exceptions warns: #warns"() {
        expect:
        compile(exceptions).any { it.contains(WARNING) } == warns

        where:
        exceptions                                                    | warns
        '{EOFException.class, FileNotFoundException.class}'             | true
        'exception = {EOFException.class, FileNotFoundException.class}' | true
        'EOFException.class'                                          | false
    }

    private List<String> compile(String exceptions) {
        def source = directory.resolve('TestController.java').toFile()
        source.text = """
package test;

import java.io.*;
import org.springframework.web.bind.annotation.*;

@RestController
public class TestController {

    @ExceptionHandler($exceptions)
    public String handle(IOException e) {
        return "";
    }
}
"""
        def compiler = ToolProvider.systemJavaCompiler
        def diagnostics = new DiagnosticCollector<JavaFileObject>()
        def options = ['-proc:full', '-d', directory.toString(), '-classpath', System.getProperty('java.class.path')]
        boolean compiled = compiler.getStandardFileManager(diagnostics, null, null).withCloseable { files ->
            compiler.getTask(null, files, diagnostics, options, null, files.getJavaFileObjects(source)).call()
        }
        assert compiled: diagnostics.diagnostics
        diagnostics.diagnostics.findAll { it.kind in [Diagnostic.Kind.WARNING, Diagnostic.Kind.MANDATORY_WARNING] }*.getMessage(Locale.ENGLISH)
    }
}
