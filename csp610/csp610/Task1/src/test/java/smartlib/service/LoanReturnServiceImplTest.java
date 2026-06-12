package smartlib.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import smartlib.domain.Fine;
import smartlib.domain.Loan;
import smartlib.domain.Member;
import smartlib.repository.FineRepository;
import smartlib.repository.LoanRepository;

/**
 * Unit tests for LoanReturnServiceImpl using Mockito for dependency mocking.
 */
class LoanReturnServiceImplTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private FineRepository fineRepository;

    @InjectMocks
    private LoanReturnServiceImpl loanReturnService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testProcessReturnWithFine() {
        // Arrange
        String loanId = "loan123";
        Member member = new Member("member1", "John Doe", "john@example.com");
        Loan loan = new Loan(loanId, member, null, LocalDate.now().minusDays(20)); // 20 days ago
        
        when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));
        
        // Act
        Fine result = loanReturnService.processReturn(loanId);
        
        // Assert
        assertNotNull(result);
        assertEquals(loanId, result.getLoan().getLoanID());
        assertEquals(3.0, result.getAmount(), 0.01); // (20-14) * 0.5 = 3.0
        verify(loanRepository).findById(loanId);
        verify(fineRepository).save(any(Fine.class));
    }

    @Test
    void testProcessReturnWithoutFine() {
        // Arrange
        String loanId = "loan123";
        Member member = new Member("member1", "John Doe", "john@example.com");
        Loan loan = new Loan(loanId, member, null, LocalDate.now().minusDays(10)); // 10 days ago
        
        when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));
        
        // Act
        Fine result = loanReturnService.processReturn(loanId);
        
        // Assert
        assertNull(result);
        verify(loanRepository).findById(loanId);
        verify(fineRepository, never()).save(any(Fine.class));
    }

    @Test
    void testProcessReturnLoanNotFound() {
        // Arrange
        String loanId = "nonexistent";
        when(loanRepository.findById(loanId)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            loanReturnService.processReturn(loanId);
        });
        
        verify(loanRepository).findById(loanId);
        verify(fineRepository, never()).save(any(Fine.class));
    }
}