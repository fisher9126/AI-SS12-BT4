// FILE: src/test/java/com/rikkei/ekyc/service/CustomerServiceImplTest.java
// BÀI TẬP 04 — File 04: Unit Test cho luồng Đăng ký tài khoản (JUnit 5 + Mockito)
package com.rikkei.ekyc.service;

import com.rikkei.ekyc.dto.RegistrationRequest;
import com.rikkei.ekyc.dto.RegistrationResponse;
import com.rikkei.ekyc.entity.Customer;
import com.rikkei.ekyc.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit Test cho CustomerServiceImpl — luồng đăng ký mở tài khoản.
 * Dùng Mockito để mock CustomerRepository, không đụng tới database thật.
 */
@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerServiceImpl customerService;

    private RegistrationRequest validRequest;

    @BeforeEach
    void setUp() {
        // Chuẩn bị một request hợp lệ dùng chung cho nhiều test
        validRequest = new RegistrationRequest();
        validRequest.setFullName("Nguyen Van An");
        validRequest.setEmail("an.nguyen@gmail.com");
        validRequest.setPhone("0912345678");
        validRequest.setCitizenId("012345678901");
    }

    @Test
    @DisplayName("TC_P01 - Đăng ký thành công (happy path)")
    void register_Success() {
        // Giả lập: email và citizenId chưa tồn tại
        when(customerRepository.existsByEmail(validRequest.getEmail())).thenReturn(false);
        when(customerRepository.existsByCitizenId(validRequest.getCitizenId())).thenReturn(false);
        // Giả lập save trả về customer có id
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
            Customer c = invocation.getArgument(0);
            c.setId(1L);
            return c;
        });

        RegistrationResponse response = customerService.register(validRequest);

        assertNotNull(response);
        assertEquals(1L, response.getAccountId());
        assertEquals("PENDING", response.getStatus());
        assertNotNull(response.getAccountNumber());
        assertEquals(12, response.getAccountNumber().length());
        verify(customerRepository, times(1)).save(any(Customer.class));
    }

    @Test
    @DisplayName("TC_N05 - Thất bại do email đã tồn tại")
    void register_DuplicateEmail_ShouldThrow() {
        when(customerRepository.existsByEmail(validRequest.getEmail())).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> customerService.register(validRequest));
        assertEquals("email đã được sử dụng", ex.getMessage());
        // Không được lưu khi email trùng
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    @DisplayName("TC_N10 - Thất bại do citizenId đã tồn tại")
    void register_DuplicateCitizenId_ShouldThrow() {
        when(customerRepository.existsByEmail(validRequest.getEmail())).thenReturn(false);
        when(customerRepository.existsByCitizenId(validRequest.getCitizenId())).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> customerService.register(validRequest));
        assertEquals("citizenId đã được sử dụng", ex.getMessage());
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    @DisplayName("Kiểm tra status mặc định luôn là PENDING")
    void register_DefaultStatusIsPending() {
        when(customerRepository.existsByEmail(any())).thenReturn(false);
        when(customerRepository.existsByCitizenId(any())).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
            Customer c = invocation.getArgument(0);
            c.setId(2L);
            return c;
        });

        RegistrationResponse response = customerService.register(validRequest);
        assertEquals("PENDING", response.getStatus());
    }
}

/* ---------------------------------------------------------------------------
 * GHI CHÚ — Test validation tầng Controller (TC_N01..N09, TC_B01..B09):
 * Các test case validation định dạng (email/phone/citizenId sai, để trống,
 * quá dài/ngắn) nên được kiểm thử ở tầng Controller bằng @WebMvcTest +
 * MockMvc, vì ràng buộc @NotBlank/@Email/@Pattern do Spring xử lý trước khi
 * vào Service. Ví dụ khung test:
 *
 * @WebMvcTest(CustomerController.class)
 * class CustomerControllerTest {
 *     @Autowired MockMvc mockMvc;
 *     @MockBean CustomerService customerService;
 *
 *     @Test
 *     void register_InvalidPhone_ShouldReturn400() throws Exception {
 *         String body = "{\"fullName\":\"Nguyen Van An\",\"email\":\"a@gmail.com\"," +
 *                       "\"phone\":\"0212345678\",\"citizenId\":\"012345678901\"}";
 *         mockMvc.perform(post("/api/v1/customers/register")
 *                 .contentType(MediaType.APPLICATION_JSON).content(body))
 *                 .andExpect(status().isBadRequest());
 *     }
 * }
 *
 * CÁCH CHẠY TEST:  mvn test
 * --------------------------------------------------------------------------- */
