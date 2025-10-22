
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.swing.JFileChooser;
public class CreateFile {
    private Record record;
    private RandomAccessFile file;
    String [] last = {"Dichter","Schmidt","Lara","Williams","Randolph",
            "Suguri","Thomas", "Dustin", "Glen"};
    String [] first = {"Julius", "Fred", "Ervin", "Ron", "Alvin",
            "Jangkun","Rogers","Keller","Medina"};
    int [] account = { 1001, 1003, 1005, 1006, 1102,5556,1009,2388, 5575 };
    double [] bal = {1075.35, 755, 23000, 45000, 115560.77, 3005.11,1000000,
            12000, 34200 };
    public CreateFile() {
        try
        {
            JFileChooser fc = new JFileChooser(".");
            File f = null;
            int option = fc.showOpenDialog(null);
            if (option == JFileChooser.APPROVE_OPTION)
                f = fc.getSelectedFile();
            String filename = f.getName();
            Path path = Paths.get("./", filename);
            Files.deleteIfExists(path);
            file = new RandomAccessFile( "rand9.dat", "rw" );
            for (int i = 0 ; i < last.length ; i++) {
                record = new Record(first[i], last[i], account[i], bal[i]);
                record.write(file); }
        }
        catch( IOException e )
        {
            System.err.println( "File not opened properly\n" + e.toString() );
            System.exit(1);
        }
        try { file.close(); }
        catch (IOException ioe) { }
    }
    public static void main( String args[] ) {
        CreateFile accounts = new CreateFile();
        System.out.println("File Created");
    } }