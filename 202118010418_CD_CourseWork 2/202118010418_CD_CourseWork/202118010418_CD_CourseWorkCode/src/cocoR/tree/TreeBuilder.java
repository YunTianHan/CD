package cocoR.tree;

public class TreeBuilder {
    public static void main(String[] args){
        String inFileName = "C:\\Users\\zhoul\\Desktop\\202118010418_CD_CourseWork\\src\\cocoR\\tree\\tree.txt";
        Scanner scanner = new Scanner(inFileName);
        Parser parser = new Parser(scanner);
        parser.Parse();
        System.out.println(parser.errors.count + " errors detected");
    }
}
