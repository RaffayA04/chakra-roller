package Practice;
import java.util.*;
import java.util.random.*;

public class chakraRoller {
	static int reserves;
	static String ageGroup;
	static int dieCount;
	static Scanner console = new Scanner (System.in);
	static Random rand = new Random();

	public static void main(String[] args) {
		
		age();
		chakraDice();

	}
	
	public static void age()
	{
		System.out.println("Enter OC age: ");
		int age = console.nextInt();
		if (age <= 14)
		{
			ageGroup = "Child";
			dieCount = 3;
		}
		else if (age>=14 && age<=18)
		{
			ageGroup = "Young";
			dieCount = 5;
		}
		else
		{
			ageGroup = "Adult";
			dieCount = 7;
		}
		//ask for age, store in variable, then test it against some ifs to see what category they fall in
	}
	
	public static void chakraDice()
	//
	{
		
			if (ageGroup.equals("Child")) {
				reserveCalc();
			}
			else if (ageGroup.equals("Young"))
			{
				reserveCalc();
			}
			else if(ageGroup.equals("Adult"))
			{
				reserveCalc();
			}
	}
	public static void reserveCalc()
	{
		int dice;
		for (int i = 1; i<=dieCount; i++) 
		{
			dice = rand.nextInt(10)+1;
			if (dice >=9) {
				dieCount++;
			}
			System.out.print(dice + " ");
			
			reserves += dice;
				
		}
		System.out.println("\nYour chakra reserves are at: " + reserves * 10);
	}
	public static void tipTheScales() {
		System.out.println("Do you have a KKG? Y or N: ");
		String reply = console.next();
		if (reply.equalsIgnoreCase("Y"))
		{
			System.out.println("You have 3 TTS, would you like to A) Maximize the lowest roll or B) Re-roll the lowest?");
		}
		else {
			System.out.println("You have 2 TTS, would you like to A) Maximize the lowest roll or B) Re-roll the lowest?");
		}
		String ttsReply = console.next();
		if (ttsReply.equalsIgnoreCase("A"))
		{
			System.out.println("Replace your lowest roll with a 10, exploding dice are as follows: ");
			for(int i = 1; i<=dieCount; i++)
			{
				if(dice>=9)
				{
					dieCount++;
				}
				System.out.print(dice + " ");
			}
		}
	}
}
