# YourDrobe – Digital Wardrobe Management App

YourDrobe is an Android application developed for **CS2063 – Mobile Application Development** at the University of New Brunswick.

The application aims to simplify wardrobe management and everyday outfit planning by allowing users to organize their clothing digitally and create outfits using items they already own.

Our project focuses on the question:

**How do we make it easier for people to create cohesive outfits with the clothing they already own?**

## Features

YourDrobe is designed to include the following features:

- **Digital Wardrobe:** Upload photos of clothing items and organize them into categories.
- **Clothing Recognition:** Use image recognition to identify clothing items and their characteristics.
- **Outfit Planning:** Create and manage outfits using items from the user's wardrobe.
- **Weather Integration:** Retrieve current weather conditions and forecast information to support weather-appropriate outfit planning.
- **Outfit Recommendations:** Suggest clothing combinations based on factors such as colour, pattern, and weather.

## Development Progress

The following components have been implemented or started:

- Initial Android application setup using Kotlin and XML.
- Basic application navigation, including login, home, wardrobe, outfit planning, outfit creator, and settings screens.
- Data models for clothing items, clothing categories, and outfits.
- Integration with the Open-Meteo weather API using Retrofit and Kotlin Coroutines.
- Initial AI-based clothing image recognition functionality.
- Preliminary user interface designs and low-fidelity prototypes.

Development is ongoing, with a focus on completing wardrobe management, outfit creation, personalized recommendations, and improving the overall user interface.

## Technologies Used

- **Kotlin** – Application development
- **Android Studio** – Development environment
- **XML** – User interface layouts
- **Retrofit** – Weather API requests
- **Kotlin Coroutines** – Asynchronous operations
- **Open-Meteo API** – Weather information
- **Git & GitHub** – Version control and collaboration

## Project Structure

YourDrobe uses a layered architecture to separate the application's responsibilities:

- **UI Layer:** Activities, screens, and user interactions.
- **Domain Layer:** Clothing and outfit models and application logic.
- **Data Layer:** Data management, repositories, and external API communication.

## Team Members

**CS2063 – Team 1**

- Mackenzie Carter
- Shahrzad Sarrafizadeh Rafsanjani
- Kyle DeMerchant

University of New Brunswick  
Fall 2026
