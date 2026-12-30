import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.jacoco.core.analysis.Analyzer;
import org.jacoco.core.analysis.CoverageBuilder;
import org.jacoco.core.analysis.IClassCoverage;
import org.jacoco.core.analysis.ICounter;
import org.jacoco.core.analysis.ILine;
import org.jacoco.core.analysis.IMethodCoverage;
import org.jacoco.core.tools.ExecFileLoader;

/// Reports the code coverage of the lines and branches of a Processing sketch.
///
/// Processing converts a sketch to a Java class, of which JaCoCo measures the coverage.
/// Here, the lines in that class are converted back to the lines in the sketch.
/// The 'main' method is ignored, as Processing adds it: it is not in the sketch.
///
/// Usage: coverage_report [.exec file] [.class file] [.java file] [.pde file] [resulting lcov file]
///
/// Fails if the code coverage is below 100%
class coverage_report
{
  public static void main(final String[] args) throws Exception
  {
    final ExecFileLoader loader = new ExecFileLoader();
    loader.load(new File(args[0]));
    final CoverageBuilder builder = new CoverageBuilder();
    try (InputStream file = new FileInputStream(args[1]))
    {
      new Analyzer(loader.getExecutionDataStore(), builder).analyzeClass(file, args[1]);
    }
    final IClassCoverage sketch = builder.getClasses().iterator().next();
    final List<String> java_lines = Files.readAllLines(Path.of(args[2]));
    final List<String> pde_lines = Files.readAllLines(Path.of(args[3]));

    // In the Java file, the sketch starts after the start of the class and an empty line
    int n_added = 0;
    while (!java_lines.get(n_added).startsWith("public class ")) ++n_added;
    n_added += 2;

    int main_first = 0;
    int main_last = -1;
    for (final IMethodCoverage method: sketch.getMethods())
    {
      if (!method.getName().equals("main")) continue;
      main_first = method.getFirstLine();
      main_last = method.getLastLine();
    }

    final StringBuilder lcov = new StringBuilder("SF:" + args[3] + "\n");
    final List<String> problems = new ArrayList<>();
    int n_lines = 0;
    int n_branches = 0;
    int n_branches_run = 0;
    for (int i = sketch.getFirstLine(); i <= sketch.getLastLine(); ++i)
    {
      final ILine line = sketch.getLine(i);
      if (line.getStatus() == ICounter.EMPTY || (i >= main_first && i <= main_last)) continue;
      final int pde_line = find_pde_line(i, java_lines, pde_lines, n_added);
      if (pde_line == -1) continue;
      final boolean is_run = line.getInstructionCounter().getCoveredCount() > 0;
      ++n_lines;
      lcov.append("DA:" + pde_line + "," + (is_run ? 1 : 0) + "\n");
      final ICounter branches = line.getBranchCounter();
      for (int j = 0; j != branches.getTotalCount(); ++j)
      {
        final boolean is_taken = j < branches.getCoveredCount();
        lcov.append("BRDA:" + pde_line + ",0," + j + "," + (is_taken ? 1 : 0) + "\n");
        ++n_branches;
        if (is_taken) ++n_branches_run;
      }
      if (!is_run) problems.add("Line " + pde_line + " is not run");
      if (branches.getMissedCount() != 0) problems.add("Line " + pde_line + " has a branch that is not taken");
    }
    lcov.append("end_of_record\n");
    Files.writeString(Path.of(args[4]), lcov);

    System.out.println("Code coverage: " + n_lines + " lines, of which "
      + problems.stream().filter(p -> p.endsWith("not run")).count() + " not run, and "
      + n_branches_run + " of " + n_branches + " branches taken");
    problems.forEach(System.out::println);
    if (!problems.isEmpty() || n_lines == 0) System.exit(1);
  }

  /// Get the line number in the sketch, or -1 for the line where the class starts
  private static int find_pde_line(
    final int java_line, final List<String> java_lines, final List<String> pde_lines, final int n_added
  )
  {
    final String text = java_lines.get(java_line - 1);
    // Processing moves this line of 'setup' to a method of its own
    if (text.contains("void settings()"))
    {
      for (int i = 0; i != pde_lines.size(); ++i)
      {
        if (pde_lines.get(i).trim().matches("(fullScreen|size) ?\\(.*\\);.*")) return i + 1;
      }
    }
    if (text.startsWith("public class ")) return -1;
    final int pde_line = java_line - n_added;
    // Processing makes the methods public, colors integers, floating point values floats and has its own conversions
    final String expected = pde_lines.get(pde_line - 1).trim().replaceAll("\\bcolor (?=\\w)", "int ");
    final String original = text.trim()
      .replace("public ", "")
      .replaceAll("(\\d)f\\b", "$1")
      .replaceAll("PApplet\\.parse(Int|Float|Char|Boolean|Byte)\\(", "$1(");
    if (!original.equalsIgnoreCase(expected))
    {
      throw new IllegalStateException("Different lines: '" + text + "' and '" + expected + "'");
    }
    return pde_line;
  }
}
