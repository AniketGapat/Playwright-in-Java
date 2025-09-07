package com.example.playwright;

public class MockSearchResponses {
    public static final String SINGLE_SEARCH_API_RESPONSE = """
            {
                "current_page": 1,
                "data": [
                    {
                        "id": "01K47GA160S0GRK1S324P123AQ",
                        "name": "Super Pliers",
                        "description": "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Mauris viverra felis nec pellentesque feugiat. Donec faucibus arcu maximus, convallis nisl eu, placerat dolor. Morbi finibus neque nec tincidunt pharetra. Sed eget tortor malesuada, mollis enim id, condimentum nisi. In viverra quam at bibendum ultricies. Aliquam quis eros ex. Etiam at pretium massa, ut pharetra tortor. Sed vel metus sem. Suspendisse ac molestie turpis. Duis luctus justo massa, faucibus ornare eros elementum et. Vestibulum quis nisl vitae ante dapibus tempor auctor ut leo. Mauris consectetur et magna at ultricies. Proin a aliquet turpis.",
                        "price": 14.35,
                        "is_location_offer": false,
                        "is_rental": false,
                        "in_stock": true,
                        "product_image": {
                            "id": "01K47GA15GXT4SXW95PPG7S3KZ",
                            "by_name": "Helinton Fantin",
                            "by_url": "https://unsplash.com/@fantin",
                            "source_name": "Unsplash",
                            "source_url": "https://unsplash.com/photos/W8BNwvOvW4M",
                            "file_name": "pliers01.avif",
                            "title": "Super pliers"
                        }
                    }
                ],
                 "from": 1,
                 "last_page": 1,
                 "per_page": 9,
                 "to": 1,
                 "total": 1 
            }        
        """;

    public static final String NO_SEARCH_API_RESPONSE = """
            {
                "current_page": 1,
                "data": [],
                 "from": null,
                 "last_page": 1,
                 "per_page": 9,
                 "to": null,
                 "total": 0 
            }        
        """;

    public record User(String first_name, String last_name, String address,
                       String city, String state,String country, String postal_code,
                       String email, String password, String phone, String dob) {
        public static User randomUser(){
            return new User("John", "Doe", "123 Main St", "Anytown", "Anystate",
                    "Anycountry", "12345", "aniket@test.com", "password123", "123-456-7890", "1997-03-03");
        }
    }
}
