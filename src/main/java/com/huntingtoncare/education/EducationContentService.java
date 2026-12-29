package com.huntingtoncare.education;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class EducationContentService {
    private static final List<EducationArticle> ENGLISH = List.of(
            new EducationArticle("overview", "Understanding Huntington’s Disease", "A brief overview",
                    "Huntington’s Disease is an inherited condition that affects brain cells over time. It can affect movement, thinking, and mood. Each person’s experience is different, and a qualified clinician can help with individual questions."),
            new EducationArticle("care-team", "Working with a care team", "Supportive care",
                    "Care may involve neurologists and other qualified professionals working with the person and family. Bring questions and a current medicine list to appointments. Do not change prescribed treatment without speaking with the prescribing clinician."),
            new EducationArticle("family", "Family and genetic conversations", "Learning together",
                    "Huntington’s Disease can run in families. A genetics professional can explain testing, inheritance, privacy, and family-planning questions. Decisions about testing are personal and should be made with qualified support."),
            new EducationArticle("daily-life", "Daily support and wellbeing", "Practical information",
                    "Predictable routines, clear communication, and practical support can make daily tasks easier. New or worsening symptoms should be discussed with a qualified doctor. Seek immediate emergency help for an emergency."));
    private static final List<EducationArticle> MARATHI = List.of(
            new EducationArticle("overview", "हंटिंग्टन रोग समजून घेणे", "थोडक्यात माहिती",
                    "हंटिंग्टन रोग हा आनुवंशिक आजार आहे. कालांतराने मेंदूतील पेशींवर त्याचा परिणाम होऊ शकतो. हालचाल, विचार आणि मनःस्थितीवर परिणाम वेगवेगळ्या व्यक्तींमध्ये वेगवेगळा असतो. वैयक्तिक प्रश्नांसाठी पात्र डॉक्टरांचा सल्ला घ्या."),
            new EducationArticle("care-team", "काळजी घेणाऱ्या पथकाशी संवाद", "आधार देणारी काळजी",
                    "न्यूरोलॉजिस्ट आणि इतर पात्र आरोग्यतज्ज्ञ व्यक्ती व कुटुंबासोबत काळजीचे नियोजन करू शकतात. भेटीला प्रश्न आणि सध्या घेत असलेल्या औषधांची यादी घेऊन जा. डॉक्टरांशी बोलल्याशिवाय औषध किंवा उपचारांमध्ये बदल करू नका."),
            new EducationArticle("family", "कुटुंब आणि जनुकीय माहिती", "एकत्र शिकणे",
                    "हंटिंग्टन रोग कुटुंबात आनुवंशिकरित्या येऊ शकतो. जनुकीय तज्ज्ञ चाचणी, आनुवंशिकता, गोपनीयता आणि कुटुंब नियोजनाविषयी माहिती देऊ शकतात. चाचणीबाबतचे निर्णय वैयक्तिक असतात; पात्र तज्ज्ञांची मदत घ्या."),
            new EducationArticle("daily-life", "दैनंदिन आधार आणि स्वास्थ्य", "उपयुक्त माहिती",
                    "नियमित दिनक्रम, स्पष्ट संवाद आणि व्यावहारिक मदत यामुळे दैनंदिन कामे सोपी होऊ शकतात. नवीन किंवा वाढणाऱ्या लक्षणांबद्दल पात्र डॉक्टरांशी बोला. आपत्कालीन परिस्थितीत तातडीची मदत घ्या."));

    public List<EducationArticle> list(String language) {
        return switch (language == null ? "en" : language.toLowerCase(Locale.ROOT)) {
            case "en" -> ENGLISH;
            case "mr" -> MARATHI;
            default -> throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "Language must be en or mr");
        };
    }

    public record EducationArticle(String id, String title, String category, String content) { }
}