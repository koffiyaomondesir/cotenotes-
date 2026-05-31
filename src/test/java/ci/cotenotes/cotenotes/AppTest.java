package ci.cotenotes.cotenotes;

import ci.cotenotes.service.MoyenneService;
import ci.cotenotes.model.Evaluation;
import ci.cotenotes.model.Note;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import java.util.List;

public class AppTest {

    private final MoyenneService service = new MoyenneService();

    @Test
    public void testMoyenneSimple() {
        Evaluation ev = new Evaluation("DS1", Evaluation.Type.DEVOIR, 1.0, 1);
        ev.setId(1);
        Note note = new Note(14.0, 1, 1);
        double moy = service.calculerMoyenne(
            Arrays.asList(ev), Arrays.asList(note));
        assertEquals(14.0, moy);
    }

    @Test
    public void testMoyennePonderee() {
        Evaluation ev1 = new Evaluation("DS1", Evaluation.Type.DEVOIR, 2.0, 1);
        ev1.setId(1);
        Evaluation ev2 = new Evaluation("DS2", Evaluation.Type.DEVOIR, 1.0, 1);
        ev2.setId(2);
        Note n1 = new Note(16.0, 1, 1);
        Note n2 = new Note(10.0, 1, 2);
        double moy = service.calculerMoyenne(
            Arrays.asList(ev1, ev2), Arrays.asList(n1, n2));
        // (16×2 + 10×1) / (2+1) = 42/3 = 14
        assertEquals(14.0, moy);
    }

    @Test
    public void testNoteNull() {
        Evaluation ev = new Evaluation("DS1", Evaluation.Type.DEVOIR, 1.0, 1);
        ev.setId(1);
        double moy = service.calculerMoyenne(
            Arrays.asList(ev), List.of());
        assertEquals(0.0, moy);
    }

    @Test
    public void testMentions() {
        assertEquals("Très bien",  service.getMention(17.0));
        assertEquals("Bien",       service.getMention(15.0));
        assertEquals("Assez bien", service.getMention(13.0));
        assertEquals("Passable",   service.getMention(11.0));
        assertEquals("Insuffisant",service.getMention(8.0));
    }
}