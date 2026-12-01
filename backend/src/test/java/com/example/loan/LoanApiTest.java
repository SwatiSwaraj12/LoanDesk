package com.example.loan;

import com.example.loan.repository.LoanRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:loan_api_test;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class LoanApiTest {
    private static final String BASE_PATH = "/api/loans";
    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private LoanRepository repository;

    @BeforeEach
    void clearDatabase() {
        repository.deleteAll();
    }

    @Test
    void submitsApplicationAndGetsItById() throws Exception {
        String location = submit("40000", "AUTO_APPROVED");
        mvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applicantName").value("Sample Applicant"))
                .andExpect(jsonPath("$.email").value("sample@example.test"))
                .andExpect(jsonPath("$.monthlyEmi").value(4000.00))
                .andExpect(jsonPath("$.dtiPercentage").value(40.00))
                .andExpect(jsonPath("$.totalPayable").value(40000.00))
                .andExpect(jsonPath("$.totalInterest").value(0.00))
                .andExpect(jsonPath("$.reason").isNotEmpty())
                .andExpect(jsonPath("$.submittedAt").isNotEmpty());
    }

    @Test
    void listsFiltersAndCountsAllDecisionTiers() throws Exception {
        submit("40000", "AUTO_APPROVED");
        String review = submit("50000", "MANUAL_REVIEW");
        String rejected = submit("50000.01", "AUTO_REJECTED");

        mvc.perform(get(BASE_PATH))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].id").value(idFrom(rejected)));
        mvc.perform(get(BASE_PATH).param("status", "MANUAL_REVIEW"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(idFrom(review)));
        mvc.perform(get(BASE_PATH + "/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.approved").value(1))
                .andExpect(jsonPath("$.manualReview").value(1))
                .andExpect(jsonPath("$.rejected").value(1));
    }

    @Test
    void returnsZerosAndAnEmptyListBeforeAnyApplications() throws Exception {
        mvc.perform(get(BASE_PATH + "/stats"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"total":0,"approved":0,"manualReview":0,"rejected":0}
                        """));
        mvc.perform(get(BASE_PATH))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void validatesEveryInputAndDoesNotSaveAnInvalidApplication() throws Exception {
        mvc.perform(post(BASE_PATH).contentType(MediaType.APPLICATION_JSON).content("""
                {"applicantName":" ","email":"bad","loanAmount":0,"monthlyIncome":-1,
                 "tenureMonths":0,"annualInterestRate":-0.01}
                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.applicantName").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.loanAmount").exists())
                .andExpect(jsonPath("$.fieldErrors.monthlyIncome").exists())
                .andExpect(jsonPath("$.fieldErrors.tenureMonths").exists())
                .andExpect(jsonPath("$.fieldErrors.annualInterestRate").exists());

        mvc.perform(get(BASE_PATH + "/stats")).andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void rejectsMalformedBodiesAndFractionalTenure() throws Exception {
        mvc.perform(post(BASE_PATH).contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").exists());
        mvc.perform(post(BASE_PATH).contentType(MediaType.APPLICATION_JSON).content("""
                {"applicantName":"Sample Applicant","email":"sample@example.test","loanAmount":40000,
                 "monthlyIncome":10000,"tenureMonths":10.5,"annualInterestRate":0}
                """))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").exists());
    }

    @Test
    void returnsHelpfulErrorsForIdsAndFilters() throws Exception {
        mvc.perform(get(BASE_PATH + "/1000000"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Application 1000000 was not found."));
        mvc.perform(get(BASE_PATH + "/0"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").exists());
        mvc.perform(get(BASE_PATH + "/abc"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").exists());
        mvc.perform(get(BASE_PATH).param("status", "UNKNOWN"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").exists());
    }

    @Test
    void allowsFrontendPreflight() throws Exception {
        mvc.perform(options(BASE_PATH)
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
    }

    private String submit(String amount, String expectedStatus) throws Exception {
        String body = """
                {"applicantName":" Sample Applicant ","email":"sample@example.test","loanAmount":%s,
                 "monthlyIncome":10000,"tenureMonths":10,"annualInterestRate":0}
                """.formatted(amount);
        var response = mvc.perform(post(BASE_PATH).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(expectedStatus))
                .andReturn().getResponse();
        long id = json.readTree(response.getContentAsString()).get("id").asLong();
        String location = BASE_PATH + "/" + id;
        org.assertj.core.api.Assertions.assertThat(response.getHeader("Location")).isEqualTo(location);
        return location;
    }

    private int idFrom(String location) {
        return Integer.parseInt(location.substring(BASE_PATH.length() + 1));
    }
}
