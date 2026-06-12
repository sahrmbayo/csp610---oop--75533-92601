package smartlib.generics;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class PaginatedResultTest {

    private List<String> sampleData;

    @BeforeEach
    void setUp() {
        sampleData = Arrays.asList("A", "B", "C", "D", "E", "F", "G", "H", "I", "J");
    }

    @Test
    void constructor_WithValidParameters_ShouldCreatePaginatedResult() {
        List<String> content = Arrays.asList("A", "B", "C");
        PaginatedResult<String> result = new PaginatedResult<>(content, 0, 3, 10);
        
        assertEquals(content, result.getContent());
        assertEquals(0, result.getPageNumber());
        assertEquals(3, result.getPageSize());
        assertEquals(10, result.getTotalElements());
        assertEquals(4, result.getTotalPages()); // ceil(10/3) = 4
        assertEquals(3, result.getNumberOfElements());
    }

    @Test
    void constructor_WithNegativePageNumber_ShouldAdjustToZero() {
        List<String> content = Arrays.asList("A", "B");
        PaginatedResult<String> result = new PaginatedResult<>(content, -1, 2, 5);
        
        assertEquals(0, result.getPageNumber());
    }

    @Test
    void constructor_WithZeroOrNegativePageSize_ShouldAdjustToOne() {
        List<String> content = Arrays.asList("A", "B");
        PaginatedResult<String> result = new PaginatedResult<>(content, 0, 0, 5);
        
        assertEquals(1, result.getPageSize());
    }

    @Test
    void constructor_WithNegativeTotalElements_ShouldAdjustToZero() {
        List<String> content = Arrays.asList("A", "B");
        PaginatedResult<String> result = new PaginatedResult<>(content, 0, 2, -5);
        
        assertEquals(0, result.getTotalElements());
        assertEquals(0, result.getTotalPages());
    }

    @Test
    void constructor_WithNullContent_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> 
            new PaginatedResult<>(null, 0, 5, 10));
    }

    @Test
    void getContent_ShouldReturnUnmodifiableList() {
        List<String> content = Arrays.asList("A", "B");
        PaginatedResult<String> result = new PaginatedResult<>(content, 0, 2, 5);
        List<String> resultContent = result.getContent();
        
        assertEquals(content, resultContent);
        
        // Attempt to modify the returned list should fail
        assertThrows(UnsupportedOperationException.class, () -> 
            resultContent.add("C"));
    }

    @Test
    void isFirst_ShouldReturnTrueForFirstPage() {
        PaginatedResult<String> result = new PaginatedResult<>(Arrays.asList("A"), 0, 5, 10);
        assertTrue(result.isFirst());
    }

    @Test
    void isFirst_ShouldReturnFalseForNonFirstPage() {
        PaginatedResult<String> result = new PaginatedResult<>(Arrays.asList("A"), 1, 5, 10);
        assertFalse(result.isFirst());
    }

    @Test
    void isLast_ShouldReturnTrueForLastPage() {
        PaginatedResult<String> result = new PaginatedResult<>(Arrays.asList("A", "B"), 1, 5, 10);
        assertTrue(result.isLast()); // Page 1 of 2 (0-indexed)
    }

    @Test
    void isLast_ShouldReturnTrueWhenTotalPagesIsZero() {
        PaginatedResult<String> result = new PaginatedResult<>(Collections.emptyList(), 0, 5, 0);
        assertTrue(result.isLast());
    }

    @Test
    void isLast_ShouldReturnFalseForNonLastPage() {
        PaginatedResult<String> result = new PaginatedResult<>(Arrays.asList("A"), 0, 5, 15);
        assertFalse(result.isLast()); // Page 0 of 3
    }

    @Test
    void hasPrevious_ShouldReturnTrueWhenNotFirstPage() {
        PaginatedResult<String> result = new PaginatedResult<>(Arrays.asList("A"), 1, 5, 10);
        assertTrue(result.hasPrevious());
    }

    @Test
    void hasPrevious_ShouldReturnFalseWhenFirstPage() {
        PaginatedResult<String> result = new PaginatedResult<>(Arrays.asList("A"), 0, 5, 10);
        assertFalse(result.hasPrevious());
    }

    @Test
    void hasNext_ShouldReturnTrueWhenNotLastPage() {
        PaginatedResult<String> result = new PaginatedResult<>(Arrays.asList("A"), 0, 5, 15);
        assertTrue(result.hasNext());
    }

    @Test
    void hasNext_ShouldReturnFalseWhenLastPage() {
        PaginatedResult<String> result = new PaginatedResult<>(Arrays.asList("A", "B"), 1, 5, 10);
        assertFalse(result.hasNext());
    }

    @Test
    void getNumberOfElements_ShouldReturnSizeOfContent() {
        List<String> content = Arrays.asList("A", "B", "C", "D");
        PaginatedResult<String> result = new PaginatedResult<>(content, 0, 4, 20);
        
        assertEquals(4, result.getNumberOfElements());
    }

    @Test
    void getNumberOfElements_ShouldReturnZeroForEmptyContent() {
        PaginatedResult<String> result = new PaginatedResult<>(Collections.emptyList(), 0, 5, 0);
        
        assertEquals(0, result.getNumberOfElements());
    }

    @Test
    void equalsAndHashCode_ShouldWorkCorrectly() {
        List<String> content1 = Arrays.asList("A", "B");
        List<String> content2 = Arrays.asList("A", "B");
        List<String> content3 = Arrays.asList("A", "C");
        
        PaginatedResult<String> result1 = new PaginatedResult<>(content1, 0, 2, 5);
        PaginatedResult<String> result2 = new PaginatedResult<>(content2, 0, 2, 5);
        PaginatedResult<String> result3 = new PaginatedResult<>(content3, 0, 2, 5);
        PaginatedResult<String> result4 = new PaginatedResult<>(content1, 1, 2, 5);
        
        // Same content and metadata should be equal
        assertEquals(result1, result2);
        assertEquals(result1.hashCode(), result2.hashCode());
        
        // Different content should not be equal
        assertNotEquals(result1, result3);
        
        // Different page number should not be equal
        assertNotEquals(result1, result4);
    }

    @Test
    void toString_ShouldReturnStringRepresentation() {
        List<String> content = Arrays.asList("A", "B");
        PaginatedResult<String> result = new PaginatedResult<>(content, 0, 2, 5);
        
        String str = result.toString();
        assertTrue(str.contains("PaginatedResult"));
        assertTrue(str.contains("content=[A, B]"));
        assertTrue(str.contains("pageNumber=0"));
        assertTrue(str.contains("pageSize=2"));
        assertTrue(str.contains("totalElements=5"));
        assertTrue(str.contains("totalPages=3"));
    }

    @Test
    void paginationCalculations_ShouldBeCorrect() {
        // Test case 1: Exact division
        PaginatedResult<String> result1 = new PaginatedResult<>(Arrays.asList("A", "B"), 0, 2, 6);
        assertEquals(3, result1.getTotalPages()); // 6/2 = 3
        assertTrue(result1.hasNext());
        assertFalse(result1.isLast());
        
        // Test case 2: Inexact division
        PaginatedResult<String> result2 = new PaginatedResult<>(Arrays.asList("A", "B", "C"), 0, 2, 7);
        assertEquals(4, result2.getTotalPages()); // ceil(7/2) = 4
        assertTrue(result2.hasNext());
        assertFalse(result2.isLast());
        
        // Test case 3: Last page with partial content
        PaginatedResult<String> result3 = new PaginatedResult<>(Collections.singletonList("A"), 2, 2, 5);
        assertEquals(3, result3.getTotalPages()); // ceil(5/2) = 3
        assertFalse(result3.hasNext());
        assertTrue(result3.isLast());
        assertEquals(1, result3.getNumberOfElements());
        
        // Test case 4: Zero elements
        PaginatedResult<String> result4 = new PaginatedResult<>(Collections.emptyList(), 0, 5, 0);
        assertEquals(0, result4.getTotalPages());
        assertTrue(result4.isFirst());
        assertTrue(result4.isLast());
        assertFalse(result4.hasNext());
        assertFalse(result4.hasPrevious());
    }
}