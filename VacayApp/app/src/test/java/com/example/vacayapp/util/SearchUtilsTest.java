package com.example.vacayapp.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.vacayapp.entities.Excursion;
import com.example.vacayapp.entities.Vacation;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class SearchUtilsTest {

    private List<Vacation> vacations;
    private List<Excursion> excursions;

    @Before
    public void setUp() {
        vacations = new ArrayList<>();
        vacations.add(new Vacation(1, "Paris Trip", "Hotel de Paris", "07/01/2025", "07/10/2025"));
        vacations.add(new Vacation(2, "London Trip", "The Savoy", "08/15/2025", "08/20/2025"));
        vacations.add(new Vacation(3, "Tokyo Visit", "Park Hyatt", "10/01/2025", "10/15/2025"));

        excursions = new ArrayList<>();
        excursions.add(new Excursion(1, "Eiffel Tower", 1, "07/02/2025"));
        excursions.add(new Excursion(2, "Louvre", 1, "07/03/2025"));
        excursions.add(new Excursion(3, "Big Ben", 2, "08/16/2025"));
    }

    @Test
    public void testFilterByDestination_TitleMatch() {
        List<Vacation> result = SearchUtils.filterVacations(vacations, excursions, "Paris", "", "", "");
        assertEquals(1, result.size());
        assertEquals("Paris Trip", result.get(0).getVacationTitle());
    }

    @Test
    public void testFilterByDestination_CaseInsensitive() {
        List<Vacation> result = SearchUtils.filterVacations(vacations, excursions, "london", "", "", "");
        assertEquals(1, result.size());
        assertEquals("London Trip", result.get(0).getVacationTitle());
    }

    @Test
    public void testFilterByActivity() {
        List<Vacation> result = SearchUtils.filterVacations(vacations, excursions, "", "", "", "Tower");
        assertEquals(1, result.size());
        assertEquals("Paris Trip", result.get(0).getVacationTitle());
    }

    @Test
    public void testFilterByDateRange_Overlap() {
        // Search for vacations between July 5 and July 15.
        // Paris Trip (July 1-10) should match because it ends after July 5.
        List<Vacation> result = SearchUtils.filterVacations(vacations, excursions, "", "07/05/2025", "07/15/2025", "");
        assertEquals(1, result.size());
        assertEquals("Paris Trip", result.get(0).getVacationTitle());
    }

    @Test
    public void testFilterByDateRange_NoMatch() {
        // Search for vacations in September. None match.
        List<Vacation> result = SearchUtils.filterVacations(vacations, excursions, "", "09/01/2025", "09/30/2025", "");
        assertTrue(result.isEmpty());
    }

    @Test
    public void testRanking_ExactMatchFirst() {
        vacations.add(new Vacation(4, "Paris", "Cheap Hostel", "11/01/2025", "11/05/2025"));
        // "Paris" (Exact) should be ranked higher than "Paris Trip" (Partial)
        List<Vacation> result = SearchUtils.filterVacations(vacations, excursions, "Paris", "", "", "");
        assertEquals(2, result.size());
        assertEquals("Paris", result.get(0).getVacationTitle());
        assertEquals("Paris Trip", result.get(1).getVacationTitle());
    }

    @Test
    public void testMultipleFilters() {
        // Paris Trip has "Eiffel Tower" activity.
        List<Vacation> result = SearchUtils.filterVacations(vacations, excursions, "Paris", "07/01/2025", "07/15/2025", "Eiffel");
        assertEquals(1, result.size());
        assertEquals("Paris Trip", result.get(0).getVacationTitle());
    }
}
