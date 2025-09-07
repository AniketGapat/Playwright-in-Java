package com.example.playwright.Tests;

import com.example.playwright.PageObjects.ContactForm;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.junit.UsePlaywright;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.nio.file.Paths;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@UsePlaywright
public class ContactFormTest {

   ContactForm contactForm;
   @BeforeEach
   public void OpenContactPage(Page page) {
        contactForm = new ContactForm(page);
        page.navigate("https://practicesoftwaretesting.com/contact");
    }
   //@DisplayName("Form with Attachment")
   @Test
   public void completeForm(Page page) throws URISyntaxException, InterruptedException {
       //contactForm.openContactPage();
       contactForm.setFirstName("Aniket");
       contactForm.setLastName("Gapat");
       contactForm.setEmail("aniket@example.com");
       contactForm.setMessage("Playwright Practice with JAVA on practice software testings contact page");
       contactForm.selectSubject("Warranty");

       Path filePath = Paths.get(ClassLoader.getSystemResource("data/sampletext.txt").toURI());
       contactForm.setAttachment(filePath);

       // Check the same file uploaded or not
       String uploadFileName = contactForm.getAttachmentInput();
       org.assertj.core.api.Assertions.assertThat(uploadFileName).endsWith("sampletext.txt");

       contactForm.submitForm();
       assertThat(page.getByRole(AriaRole.ALERT)).hasText(" Thanks for your message! We will contact you shortly. ");
   }

   //@DisplayName("MandatoryFields")
   @ParameterizedTest
   @ValueSource(strings = {"First Name", "Last Name", "Email", "Message"})
   void mandatoryFields(String fieldName, Page page) {
       //contactForm.openContactPage();
       // Fill in the field values
       contactForm.setFirstName("Aniket");
       contactForm.setLastName("Gapat");
       contactForm.setEmail("aniket@example.com");
       contactForm.setMessage("Playwright Practice with JAVA on practice software testings contact page");
       contactForm.selectSubject("Warranty");

       // Clear the specified field to make it empty
       contactForm.clearField(fieldName);
       contactForm.submitForm();

        // Check the error message for that field
       var errorMessages = page.getByRole(AriaRole.ALERT).getByText(" is required");
       assertThat(errorMessages).isVisible();
   }

   @Test
   void playwrightAssertions (Page page){
      // contactForm.openContactPage();
       contactForm.setFirstName("Aniket");
       assertThat(contactForm.getFirstNameInput()).hasValue("Aniket");
       assertThat(contactForm.getFirstNameInput()).isEnabled();
       assertThat(contactForm.getFirstNameInput()).not().isDisabled();
       assertThat(contactForm.getFirstNameInput()).isVisible();
   }

}
