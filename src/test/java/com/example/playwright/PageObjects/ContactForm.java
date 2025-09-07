package com.example.playwright.PageObjects;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import javax.security.auth.Subject;
import java.nio.file.Path;

public class ContactForm {
    private final Page page;
    private Locator firstNameField;
    private Locator lastNameField;
    private Locator emailField;
    private Locator messageField;
    private Locator subjectField;
    private Locator uploadFile;
    private Locator sendButton;

    public ContactForm(Page page) {
        this.page = page;
        this.firstNameField = page.getByLabel("First Name");
        this.lastNameField = page.getByLabel("Last Name");
        this.emailField = page.getByLabel("Email");
        this.messageField = page.getByLabel("Message");
        this.subjectField = page.getByLabel("Subject");
        this.uploadFile  = page.getByLabel("Attachment");
        this.sendButton = page.getByText("Send");
    }

    public void openContactPage() {
        page.navigate("https://practicesoftwaretesting.com/contact");
    }

    public void setFirstName(String firstName) {
        firstNameField.fill(firstName);
    }

    public void setLastName(String lastName) {
        lastNameField.fill(lastName);
    }

    public void setEmail(String email) {
        emailField.fill(email);
    }

    public void setMessage(String message) {
        messageField.fill(message);
    }

    public void selectSubject(String subject) {
        subjectField.selectOption(subject);
    }

    public void setAttachment(Path filePath) {
        page.setInputFiles("#attachment", filePath);
    }

    public void submitForm() {
        sendButton.click();
    }

    public void clearField(String fieldName) {
        page.getByLabel(fieldName).clear();
    }

    public Locator getFirstNameInput() {
        return page.getByLabel("First Name");
    }

    public String getAttachmentInput() {
        return page.getByLabel("Attachment").inputValue();
    }
}
