package ca.ufv.tutoring;
import ca.ufv.tutoring.infrastructure.MemoryStoreFactory;
import ca.ufv.tutoring.application.TutoringService;
import ca.ufv.tutoring.presentation.ConsoleUI;
import java.time.Clock;
import java.util.Scanner;
public class MemoryConsole {
 public static void main(String[] args){Clock c=Clock.systemUTC();try(var store=new MemoryStoreFactory().open(c);var input=new Scanner(System.in)){new ConsoleUI(new TutoringService(store,store,store,c),input).run();}}
}
