import com.example.tickets.IncidentTicket;
import com.example.tickets.TicketService;

import java.util.List;

public class TryIt {

    public static void main(String[] args) {
        TicketService service = new TicketService();

        // create a ticket
        IncidentTicket t1 = service.createTicket("TCK-1001", "reporter@example.com",
                "Payment failing on checkout");
        System.out.println("Created: " + t1);

        // assign returns a new object - t1 stays unchanged
        IncidentTicket t2 = service.assign(t1, "agent@example.com");
        System.out.println("\nAfter assign: " + t2);
        System.out.println("t1 still same: " + t1);

        // escalate also returns a new instance
        IncidentTicket t3 = service.escalateToCritical(t2);
        System.out.println("\nAfter escalate: " + t3);
        System.out.println("t2 unchanged: " + t2);

        // try to mutate the tags list - should throw
        List<String> tags = t3.getTags();
        System.out.println("\nTrying to add to tags from outside...");
        try {
            tags.add("HACKED");
            System.out.println("uh oh - should not have worked");
        } catch (UnsupportedOperationException e) {
            System.out.println("blocked - list is unmodifiable (good!)");
        }

        // build directly with the builder
        IncidentTicket t4 = new IncidentTicket.Builder()
                .id("TCK-2002")
                .reporterEmail("admin@example.com")
                .title("Direct build test")
                .priority("LOW")
                .slaMinutes(60)
                .addTag("TEST")
                .customerVisible(true)
                .source("WEBHOOK")
                .build();
        System.out.println("\nDirect build: " + t4);

        // toBuilder lets you copy and change one field
        IncidentTicket t5 = t4.toBuilder().priority("HIGH").addTag("UPGRADED").build();
        System.out.println("\nCopied with HIGH priority: " + t5);
        System.out.println("Original still LOW: " + t4.getPriority());

        // show that validation actually catches bad input
        System.out.println("\n-- validation checks --");
        tryBad("bad email", new IncidentTicket.Builder().id("TCK-3000").reporterEmail("notemail").title("x"));
        tryBad("id too long", new IncidentTicket.Builder().id("ABCDEFGHIJKLMNOPQRSTU").reporterEmail("a@b.com").title("x"));
        tryBad("bad priority", new IncidentTicket.Builder().id("TCK-3001").reporterEmail("a@b.com").title("x").priority("URGENT"));
        tryBad("sla too low", new IncidentTicket.Builder().id("TCK-3002").reporterEmail("a@b.com").title("x").slaMinutes(3));
    }

    private static void tryBad(String label, IncidentTicket.Builder b) {
        try {
            b.build();
            System.out.println(label + ": ERROR - should have thrown");
        } catch (IllegalArgumentException e) {
            System.out.println(label + ": caught - " + e.getMessage());
        }
    }
}
