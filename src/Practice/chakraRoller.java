package Practice;
import java.util.*;
import java.util.Random.*;
import java.util.function.Supplier;

public class chakraRoller {
	static int reserves;
	static String ageGroup;
	static int dieCount;
	static Scanner console = new Scanner (System.in);
	static Random rand = new Random();
	static List<Integer> list = new ArrayList<Integer>();
	static int dice;
	static int TTS = 2;
	
	public static void main(String[] args) {
		
		age();
		chakraDice();
		tipTheScalesKKG();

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
	
	public static void tipTheScalesKKG()
	{
		
			System.out.println("\nDo you have a KKG? A) Elemental, B) Dual Elemental, C) Custom, D) Dojutsu, E) None" );
			String reply = console.next();
			if (reply.equalsIgnoreCase("A")) 
			{
				tipTheScalesChoice();
			}
			
			else if (reply.equalsIgnoreCase("B"))
			{
				TTS -= 1;
				tipTheScalesChoice();
			}
			else if (reply.equalsIgnoreCase("C"))
			{
				TTS -= 1;;
				tipTheScalesChoice();
			}
			else if (reply.equalsIgnoreCase("D"))
			{
				TTS -= 1;
				tipTheScalesChoice();
			}
			else if (reply.equalsIgnoreCase("E"))
			{
				TTS += 1;
				tipTheScalesChoice();
			}
			
	}
	
	public static void tipTheScalesChoice()
	{
		System.out.println("\nYou have " + TTS + " TTS would you like to \n\nA) Maximize the lowest or B) Re-roll");
		String reply = console.next();
		if (reply.equalsIgnoreCase("A") && TTS >= 2)
		{
			TTS -= 2;
			tipTheScales_max();
			if (TTS >= 1 )
			
			{
				tipTheScalesChoice();
			}
			
		}
		else if (reply.equalsIgnoreCase("B") && TTS >=1)
		{
			tipTheScales_reroll();
			TTS -= 1;
			if (TTS >=1)
			{
				tipTheScalesChoice();
			}
		}
		else if (reply.equalsIgnoreCase("A") && TTS <2)
		{
			System.out.println("Not enough TTS, try again! ");
			tipTheScalesChoice();
		}
	}
	
	public static void diceCalc() {
			int newDice = rand.nextInt(10)+1;
			Integer lowDice = list.stream().min(Integer::compare).get();
			if (lowDice > newDice)
			{
				System.out.println(list);
			}
			else if (newDice > lowDice)
			{
				list.remove(lowDice);
				list.add(newDice);
				int counter = 1;
				for(int i =1; i<=counter;i++)
				{
					if(newDice>=9)
					{
						newDice = rand.nextInt(10)+1;
						counter++;
						list.add(newDice);
					}
				}
				int sum = list.stream().mapToInt(Integer::intValue).sum();
				System.out.println(list.toString());	
				System.out.println("\nYour new chakra reserves are at: " + sum * 10);
			}
			
		} 
	
	public static void tipTheScales_max()
	{
		int newDice = 10;
		Integer lowDice = list.stream().min(Integer::compare).get();
		list.remove(lowDice);
		list.add(newDice);
		int counter = 1;
		for(int i =1 ; i<=counter; i++)
		{
			if (newDice >=9)
			{
				newDice = rand.nextInt(10) + 1;
				counter++;
				
				list.add(newDice);
			}
		}
		int sum = list.stream().mapToInt(Integer::intValue).sum();
		System.out.println("Your new rolls are: ");
		System.out.println(list.toString());
		System.out.println("Your new reserves are at : " + sum * 10);
	}
	
	public static void tipTheScales_reroll()
	{
		int newDice = rand.nextInt(10) + 1;
		Integer lowDice = list.stream().min(Integer::compare).get();
		if (lowDice > newDice)
		{
			System.out.println(list);
		}
		else if (newDice > lowDice)
		{
			list.remove(lowDice);
			list.add(newDice);
			int counter = 1;
			for(int i =1; i<=counter;i++)
			{
				if(newDice>=9)
				{
					newDice = rand.nextInt(10)+1;
					counter++;
					list.add(newDice);
				}
			}
	}
		int sum = list.stream().mapToInt(Integer::intValue).sum();
		System.out.println(list.toString());	
		System.out.println("\nYour new chakra reserves are at: " + sum * 10);
}
}

/*System.out.println("Do you have a KKG? A) Elemental, B) Dual Elemental, C) Custom, D) Dojutsu, E) None");
String reply = console.next();
if (reply.equalsIgnoreCase("E"))
{
	TTS = 2+1;
	System.out.println("You have " + TTS + " TTS, would you like to A) Maximize the lowest roll or B) Re-roll the lowest?");
}
else if (reply.equalsIgnoreCase("B") ||reply.equalsIgnoreCase("C") || reply.equalsIgnoreCase("D")) {
	TTS = 2-1;
	System.out.println("You have " + TTS + " TTS would you like to A) Maximize the lowest roll or B) Re-roll the lowest?");
}
else if (reply.equalsIgnoreCase("E")){
	TTS = 3;
}
else if (reply.equalsIgnoreCase("A"))
{
	TTS = 2;
	System.out.println("You have " + TTS + " TTS would you like to A) Maximize the lowest roll or B) Re-roll the lowest?");
}
String ttsReply = console.next();
if (ttsReply.equalsIgnoreCase("B"))
{
	TTS = TTS - 1;
	System.out.println("Your new rolls are: ");*/

/*else if (ttsReply.equalsIgnoreCase("A"))
{
	TTS = TTS - 2;
	System.out.println("Your new rolls are: ");
	int newDice = 10;
	Integer lowDice = list.stream().min(Integer::compare).get();
	list.remove(lowDice);
	list.add(newDice);
	int counter = 1;
	for(int i = 1; i<=counter; i++)
	{
		if(newDice>=9)
		{
			newDice = rand.nextInt(10)+1;
			counter++;
			list.add(newDice);
		}
	}
	int sum = list.stream().mapToInt(Integer::intValue).sum();
	System.out.println(list.toString());	
	System.out.println("\nYour new chakra reserves are at: " + sum * 10);
}
if (TTS <=1)
{
	System.out.println("You have " + TTS + " TTS would you like to A) Maximize the lowest roll or B) Re-roll the lowest?");
}
if (ttsReply.equalsIgnoreCase("B"))
{
	TTS = TTS - 1;
	System.out.println("Your new rolls are: ");
	int newDice = rand.nextInt(10)+1;
	Integer lowDice = list.stream().min(Integer::compare).get();
	if (lowDice > newDice)
	{
		System.out.println(list);
	}
	else if (newDice > lowDice)
	{
		list.remove(lowDice);
		list.add(newDice);
		int counter = 1;
		for(int i =1; i<=counter;i++)
		{
			if(newDice>=9)
			{
				newDice = rand.nextInt(10)+1;
				counter++;
				list.add(newDice);
			}
		}
		int sum = list.stream().mapToInt(Integer::intValue).sum();
		System.out.println(list.toString());	
		System.out.println("\nYour new chakra reserves are at: " + sum * 10);
	}
	
} 
else if (ttsReply.equalsIgnoreCase("A"))
{
	TTS = TTS - 2;
	System.out.println("Your new rolls are: ");
	int newDice = 10;
	Integer lowDice = list.stream().min(Integer::compare).get();
	list.remove(lowDice);
	list.add(newDice);
	int counter = 1;
	for(int i = 1; i<=counter; i++)
	{
		if(newDice>=9)
		{
			newDice = rand.nextInt(10)+1;
			counter++;
			list.add(newDice);
		}
	}
	int sum = list.stream().mapToInt(Integer::intValue).sum();
	System.out.println(list.toString());	
	System.out.println("\nYour new chakra reserves are at: " + sum * 10); */
