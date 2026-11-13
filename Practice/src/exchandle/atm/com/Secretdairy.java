package exchandle.atm.com;
import java.io.FileNotFoundException;
import java.io.File;
import java.util.*;

public class Secretdairy {

	public static void main(String[] args) 
	{
		try
		{
			File file = new File("secret_diary.txt");
			Scanner filereader = new Scanner(file);	
			while(filereader.hasNextLine())
			{
				System.out.println("my files says :" +filereader.nextLine());
			}
		}
		catch(FileNotFoundException error)
		{
			System.out.println("oops! the file doest found");
		}
		finally
		{
			System.out.println("Diary ended");
		}
	}

}
