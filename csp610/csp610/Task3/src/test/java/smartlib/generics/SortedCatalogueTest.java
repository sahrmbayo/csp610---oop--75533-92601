package smartlib.generics;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class SortedCatalogueTest {

    private SortedCatalogue<Integer> catalogue;
    private SortedCatalogue<String> stringCatalogue;

    @BeforeEach
    void setUp() {
        catalogue = new SortedCatalogue<>();
        stringCatalogue = new SortedCatalogue<>();
    }

    @Test
    void add_ShouldAddItemAndReturnTrue() {
        boolean added = catalogue.add(5);
        assertTrue(added);
        assertEquals(1, catalogue.size());
    }

    @Test
    void add_WithNullItem_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> 
            catalogue.add(null));
    }

    @Test
    void add_WithDuplicateItem_ShouldReturnFalse() {
        catalogue.add(5);
        boolean added = catalogue.add(5);
        assertFalse(added);
        assertEquals(1, catalogue.size());
    }

    @Test
    void addAll_ShouldAddAllItems() {
        List<Integer> items = Arrays.asList(3, 1, 4, 1, 5);
        catalogue.addAll(items);
        
        // Should only have unique items: 1, 3, 4, 5 (4 items)
        assertEquals(4, catalogue.size());
    }

    @Test
    void addAll_WithNullCollection_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> 
            catalogue.addAll(null));
    }

    @Test
    void remove_WithExistingItem_ShouldReturnTrue() {
        catalogue.add(5);
        boolean removed = catalogue.remove(5);
        assertTrue(removed);
        assertEquals(0, catalogue.size());
    }

    @Test
    void remove_WithNonExistingItem_ShouldReturnFalse() {
        boolean removed = catalogue.remove(5);
        assertFalse(removed);
    }

    @Test
    void findAll_ShouldReturnAllItemsInSortedOrder() {
        catalogue.add(3);
        catalogue.add(1);
        catalogue.add(4);
        catalogue.add(2);
        
        List<Integer> all = catalogue.findAll();
        assertEquals(4, all.size());
        assertEquals(Arrays.asList(1, 2, 3, 4), all);
    }

    @Test
    void findAll_WithEmptyCatalogue_ShouldReturnEmptyList() {
        List<Integer> all = catalogue.findAll();
        assertTrue(all.isEmpty());
    }

    @Test
    void findBy_WithPredicate_ShouldReturnMatchingItemsInSortedOrder() {
        catalogue.add(5);
        catalogue.add(2);
        catalogue.add(8);
        catalogue.add(1);
        catalogue.add(6);
        
        // Find even numbers
        List<Integer> evens = catalogue.findBy(n -> n % 2 == 0);
        assertEquals(3, evens.size());
        assertEquals(Arrays.asList(2, 6, 8), evens);
    }

    @Test
    void findBy_WithNullPredicate_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> 
            catalogue.findBy(null));
    }

    @Test
    void first_WithItems_ShouldReturnSmallestItem() {
        catalogue.add(5);
        catalogue.add(2);
        catalogue.add(8);
        
        Optional<Integer> first = catalogue.first();
        assertTrue(first.isPresent());
        assertEquals(2, first.get());
    }

    @Test
    void first_WithEmptyCatalogue_ShouldReturnEmptyOptional() {
        Optional<Integer> first = catalogue.first();
        assertTrue(first.isEmpty());
    }

    @Test
    void last_WithItems_ShouldReturnLargestItem() {
        catalogue.add(5);
        catalogue.add(2);
        catalogue.add(8);
        
        Optional<Integer> last = catalogue.last();
        assertTrue(last.isPresent());
        assertEquals(8, last.get());
    }

    @Test
    void last_WithEmptyCatalogue_ShouldReturnEmptyOptional() {
        Optional<Integer> last = catalogue.last();
        assertTrue(last.isEmpty());
    }

    @Test
    void headSet_WithPivot_ShouldReturnItemsLessThanPivot() {
        catalogue.add(1);
        catalogue.add(3);
        catalogue.add(5);
        catalogue.add(7);
        catalogue.add(9);
        
        SortedSet<Integer> head = catalogue.headSet(6);
        assertEquals(3, head.size());
        assertEquals(Arrays.asList(1, 3, 5), new ArrayList<>(head));
    }

    @Test
    void tailSet_WithPivot_ShouldReturnItemsGreaterThanOrEqualToPivot() {
        catalogue.add(1);
        catalogue.add(3);
        catalogue.add(5);
        catalogue.add(7);
        catalogue.add(9);
        
        SortedSet<Integer> tail = catalogue.tailSet(5);
        assertEquals(3, tail.size());
        assertEquals(Arrays.asList(5, 7, 9), new ArrayList<>(tail));
    }

    @Test
    void contains_WithExistingItem_ShouldReturnTrue() {
        catalogue.add(5);
        assertTrue(catalogue.contains(5));
    }

    @Test
    void contains_WithNonExistingItem_ShouldReturnFalse() {
        assertFalse(catalogue.contains(5));
    }

    @Test
    void size_ShouldReturnCorrectCount() {
        assertEquals(0, catalogue.size());
        catalogue.add(5);
        assertEquals(1, catalogue.size());
        catalogue.add(3);
        assertEquals(2, catalogue.size());
    }

    @Test
    void isEmpty_WithNoItems_ShouldReturnTrue() {
        assertTrue(catalogue.isEmpty());
    }

    @Test
    void isEmpty_WithItems_ShouldReturnFalse() {
        catalogue.add(5);
        assertFalse(catalogue.isEmpty());
    }

    @Test
    void drainTo_ShouldTransferAllItemsToDestination() {
        catalogue.add(1);
        catalogue.add(3);
        catalogue.add(2);
        
        List<Integer> destination = new ArrayList<>();
        catalogue.drainTo(destination);
        
        assertEquals(0, catalogue.size()); // Source should be empty
        assertEquals(3, destination.size());
        assertTrue(destination.containsAll(Arrays.asList(1, 2, 3)));
    }

    @Test
    void drainTo_WithNullDestination_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> 
            catalogue.drainTo(null));
    }

    @Test
    void iterator_ShouldIterateInSortedOrder() {
        catalogue.add(3);
        catalogue.add(1);
        catalogue.add(4);
        catalogue.add(2);
        
        List<Integer> iterated = new ArrayList<>();
        for (Integer item : catalogue) {
            iterated.add(item);
        }
        
        assertEquals(Arrays.asList(1, 2, 3, 4), iterated);
    }

    @Test
    void toString_ShouldContainClassNameAndItems() {
        catalogue.add(2);
        catalogue.add(1);
        
        String str = catalogue.toString();
        assertTrue(str.startsWith("SortedCatalogue"));
        assertTrue(str.contains("[1, 2]"));
    }

    @Test
    void constructorWithComparator_ShouldUseCustomOrdering() {
        // Create catalogue that sorts strings by length
        SortedCatalogue<String> lengthSorted = new SortedCatalogue<>(
                Comparator.comparingInt(String::length)
        );
        
        lengthSorted.add("apple");
        lengthSorted.add("a");
        lengthSorted.add("banana");
        
        List<String> all = lengthSorted.findAll();
        assertEquals(Arrays.asList("a", "apple", "banana"), all);
    }

    @Test
    void constructorWithNullComparator_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> 
            new SortedCatalogue<>((Comparator<String>) null));
    }
}
