package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
/**
 * Verifies registration and login flows, including successful redirects,
 * immediate dashboard access, and invalid campus email handling.
 */
@SpringBootTest
class RegistrationFlowTests {
    @Autowired WebApplicationContext context;

    @Test
    void newStudentGetsRedirectedToHomeAndCanVisitDashboardImmediately() throws Exception {
        MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        MvcResult result = mvc.perform(post("/register").with(csrf())
                .param("firstName", "Casey")
                .param("lastName", "Student")
                .param("studentId", "920001020")
                .param("email", "casey.signup@cougars.csusm.edu")
                .param("password", "Local-test-password1")
                .param("confirmPassword", "Local-test-password1"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/"))
            .andReturn();

        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
        org.junit.jupiter.api.Assertions.assertNotNull(session, "Registration must establish a session");
        mvc.perform(get("/").session(session))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
            .andExpect(content().string(containsString("Account created!")));
        mvc.perform(get("/dashboard").session(session))
            .andExpect(status().isOk());
    }

    @Test
    void invalidCampusAddressKeepsTheUserOnTheHtmlForm() throws Exception {
        MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        mvc.perform(post("/register").with(csrf())
                .param("firstName", "Casey")
                .param("lastName", "Student")
                .param("studentId", "920001030")
                .param("email", "casey@example.org")
                .param("password", "Local-test-password1")
                .param("confirmPassword", "Local-test-password1"))
            .andExpect(status().isOk())
            .andExpect(view().name("register"))
            .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
            .andExpect(content().string(containsString("Use your CSUSM email")));
    }

    @Test
    void loginRedirectsToHomeInsteadOfOldSavedError() throws Exception {
        MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        mvc.perform(post("/register").with(csrf())
                .param("firstName","Jamie").param("lastName","Tester")
                .param("studentId","920009991").param("email","redirect.regression@cougars.csusm.edu")
                .param("password","GoodPassword123").param("confirmPassword","GoodPassword123"))
            .andExpect(status().is3xxRedirection());
        mvc.perform(post("/login").with(csrf())
                .param("email","redirect.regression@cougars.csusm.edu")
                .param("password","GoodPassword123"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/"));
    }

}
