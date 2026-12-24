package app.model;
import java.time.LocalDate;
public class FollowUpTask implements Comparable<FollowUpTask>{
 private final String patientId,description; private final int priority; private final LocalDate dueDate;
 public FollowUpTask(String p,String d,int pr,LocalDate date){patientId=p;description=d;priority=pr;dueDate=date;}
 public String getPatientId(){return patientId;} public String getDescription(){return description;} public int getPriority(){return priority;} public LocalDate getDueDate(){return dueDate;}
 @Override public int compareTo(FollowUpTask o){int c=Integer.compare(o.priority,priority);return c!=0?c:dueDate.compareTo(o.dueDate);}
 @Override public String toString(){return dueDate+" | "+patientId+" | Öncelik "+priority+" | "+description;}
}
