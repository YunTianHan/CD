package CoCoR.Tree;

public class TreeBuilder{
    public static void main(String[] args){
        String inFileName = "D:\\202018010103_CD_MJCodes\\202018010103_CD_MJCode\\src\\CoCoR\\Tree\\tree.txt";
        Scanner scanner = new Scanner(inFileName);
        Parser parser = new Parser(scanner);
        parser.Parse();
        System.out.println(parser.errors.count + " errors detected");
    }
}