package Practice;
import java.util.*;
import java.util.random.*;
import java.util.function.Supplier;

public class chakraRoller {
	static int reserves;
	static String ageGroup;
	static int dieCount;
	static Scanner console = new Scanner (System.in);
	static Random rand = new Random();
	static List<Integer> list = new ArrayList<Integer>();
	static int dice;
	
	public static void main(String[] args) {
		
		age();
		chakraDice();
		//tipTheScales();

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
		//int dice;
		for (int i = 1; i<=dieCount; i++) 
		{
			dice = rand.nextInt(10)+1;
			list.add(dice);
			if (dice >=9) {
				dieCount++;
			list.add(dice);
			}
			
			reserves += dice;
			
				
		}
		int sum = list.stream().mapToInt(Integer::intValue).sum();
		System.out.println(list.toString());
		System.out.println("\nYour chakra reserves are at: " + sum * 10);
	}
	/*public static void tipTheScales() {
		System.out.println("Do you have a KKG? Y or N: ");
		String reply = console.next();
		if (reply.equalsIgnoreCase("N"))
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
			int dice;
			int j = 1;
			for(int i = 0; i<j; i++)
			{
				dice = rand.nextInt(10 + 1 );
				if(dice>=9)
				{
					j = i++;
				}
				System.out.print(dice + " ");
			}
		}
	} */
}
