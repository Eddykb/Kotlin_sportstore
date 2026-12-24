package com.example.sportstore.controller;

import com.example.sportstore.entity.*;
import com.example.sportstore.repository.*;
import com.example.sportstore.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired BrandRepository brands;
    @Autowired CategoryRepository categories;
    @Autowired ClothingRepository clothing;
    @Autowired OrderRepository orders;
    @Autowired UserRepository users;
    @Autowired UserService userService;
    @Autowired PasswordEncoder encoder;
    private Long brandId;
    private Long categoryId;
    private Long customerId;

    @BeforeEach
    void prepare() {
        orders.deleteAll();
        clothing.deleteAll();
        brands.deleteAll();
        categories.deleteAll();
        users.deleteAll();
        brandId = brands.save(new Brand("Test Brand", 2000, 5)).getId();
        categoryId = categories.save(new Category("Test Category")).getId();
        customerId = userService.save(new User("customer@example.com", "Password123", "Test", "Customer")).getId();
    }

    private String body(Object value) throws Exception { return json.writeValueAsString(value); }

    private Long id(MvcResult result) throws Exception {
        return json.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    private Map<String,Object> product(String name, int price) {
        return Map.of("modelName", name, "season", 2, "price", price, "brandId", brandId, "categoryId", categoryId);
    }

    private Clothing persistedProduct() {
        Clothing item = new Clothing(); item.setModelName("Order Product"); item.setPrice(150); item.setSeason(2);
        item.setBrand(brands.findById(brandId).orElseThrow());
        item.setCategory(categories.findById(categoryId).orElseThrow());
        return clothing.save(item);
    }

    @Test void unauthenticatedCatalogIsProtected() throws Exception {
        mvc.perform(get("/api/clothing")).andExpect(status().isUnauthorized());
    }

    @Test void loginPersistsSessionAndLogoutInvalidatesIt() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("email", "customer@example.com", "password", "WrongPassword"))))
                .andExpect(status().isUnauthorized());
        MvcResult login = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("email", "customer@example.com", "password", "Password123"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(customerId))
                .andExpect(jsonPath("$.password").doesNotExist()).andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
        assertNotNull(session);
        mvc.perform(get("/api/clothing").session(session)).andExpect(status().isOk());
        mvc.perform(get("/api/auth/me").session(session)).andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("customer@example.com"));
        mvc.perform(post("/api/auth/logout").session(session)).andExpect(status().isNoContent());
        assertTrue(session.isInvalid());
        mvc.perform(get("/api/clothing")).andExpect(status().isUnauthorized());
    }

    @Test void registrationHashesPassword() throws Exception {
        mvc.perform(post("/api/users/register").contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("email","new@example.com","password","NewPassword123","firstName","New","lastName","User"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist());
        User user = users.findByEmail("new@example.com").orElseThrow();
        assertNotEquals("NewPassword123", user.getPassword());
        assertTrue(encoder.matches("NewPassword123", user.getPassword()));
        mvc.perform(get("/api/users/{id}", user.getId()).with(user("new@example.com")))
                .andExpect(status().isOk());
        mvc.perform(put("/api/users/{id}", user.getId()).with(user("new@example.com"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("email", "new@example.com", "password", "NewPassword123",
                                "firstName", "Updated", "lastName", "User"))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.firstName").value("Updated"));
        mvc.perform(delete("/api/users/{id}", user.getId()).with(user("admin").roles("ADMIN")))
                .andExpect(status().isNoContent());
    }

    @Test @WithMockUser(roles = "ADMIN")
    void catalogCrudSearchAndDtos() throws Exception {
        MvcResult create = mvc.perform(post("/api/clothing").contentType(MediaType.APPLICATION_JSON)
                        .content(body(product("Running Jacket", 120))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.brand.name").value("Test Brand"))
                .andExpect(jsonPath("$.category.categoryName").value("Test Category")).andReturn();
        Long id = id(create);
        mvc.perform(get("/api/clothing/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.modelName").value("Running Jacket"));
        mvc.perform(get("/api/clothing/search").param("query", "running")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(put("/api/clothing/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content(body(product("Updated Jacket", 130))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.price").value(130));
        mvc.perform(delete("/api/clothing/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/clothing/{id}", id)).andExpect(status().isNotFound());
    }

    @Test @WithMockUser(roles = "ADMIN")
    void validationAndMissingReference() throws Exception {
        mvc.perform(post("/api/clothing").contentType(MediaType.APPLICATION_JSON).content(body(product("Invalid", -1))))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/clothing").contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("modelName","Missing","season",2,"price",100,"brandId",999999L,"categoryId",categoryId))))
                .andExpect(status().isNotFound());
    }

    @Test @WithMockUser(username = "customer@example.com", roles = "USER")
    void regularUserCannotChangeCatalog() throws Exception {
        mvc.perform(post("/api/clothing").contentType(MediaType.APPLICATION_JSON).content(body(product("Test", 100))))
                .andExpect(status().isForbidden());
    }

    @Test @WithMockUser(username = "customer@example.com", roles = "USER")
    void createsAndReadsOwnOrder() throws Exception {
        Clothing item = persistedProduct();
        MvcResult response = mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("userId", customerId, "clothingIds", List.of(item.getId())))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.user.id").value(customerId))
                .andExpect(jsonPath("$.totalAmount").value(150.0)).andReturn();
        Long orderId = id(response);
        mvc.perform(get("/api/orders/{id}", orderId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.orderedClothes.length()").value(1));
        mvc.perform(get("/api/orders/{id}/total", orderId)).andExpect(status().isOk())
                .andExpect(content().string("150.0"));
        mvc.perform(delete("/api/orders/{id}", orderId)).andExpect(status().isNoContent());
        mvc.perform(get("/api/orders/{id}", orderId)).andExpect(status().isNotFound());
    }

    @Test @WithMockUser(roles = "ADMIN")
    void administratorUpdatesOrderStatus() throws Exception {
        Clothing item = persistedProduct();
        MvcResult response = mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("userId", customerId, "clothingIds", List.of(item.getId())))))
                .andExpect(status().isCreated()).andReturn();
        mvc.perform(put("/api/orders/{id}/status", id(response)).contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("status", "PAID"))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("PAID"));
    }

    @Test @WithMockUser(roles = "ADMIN")
    void brandAndCategoryCrud() throws Exception {
        Long brand = id(mvc.perform(post("/api/brands").contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("name","Independent Brand","since",2010,"rating",4))))
                .andExpect(status().isCreated()).andReturn());
        Long category = id(mvc.perform(post("/api/categories").contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("categoryName","Independent Category"))))
                .andExpect(status().isCreated()).andReturn());
        mvc.perform(put("/api/brands/{id}", brand).contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("name","Independent Brand","since",2010,"rating",5))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.rating").value(5));
        mvc.perform(put("/api/categories/{id}", category).contentType(MediaType.APPLICATION_JSON)
                .content(body(Map.of("categoryName","New Category"))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.categoryName").value("New Category"));
        mvc.perform(delete("/api/brands/{id}", brand)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/categories/{id}", category)).andExpect(status().isNoContent());
    }

    @Test @WithMockUser(roles = "ADMIN")
    void testDataCanBeLoadedTwice() throws Exception {
        mvc.perform(post("/api/test-data/load-all")).andExpect(status().isOk());
        long items = clothing.count();
        mvc.perform(post("/api/test-data/load-all")).andExpect(status().isOk());
        assertEquals(items, clothing.count());
    }
}
