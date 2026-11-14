package procrastinot.logic;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import procrastinot.storage.InMemoryRepository;

public class PlannerServiceTest {

    @Test
    public void serviceCanBeCreatedWithInMemoryRepository() {
        PlannerService service = new PlannerService(new InMemoryRepository());
        assertNotNull(service);
    }

    @Test
    public void emptyRepositoryHasNoCoursesOrAssignments() {
        InMemoryRepository repository = new InMemoryRepository();
        assertTrue(repository.loadCourses().isEmpty());
        assertTrue(repository.loadAssignments().isEmpty());
    }
}
