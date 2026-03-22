package com.example.feedback.soap;

import com.example.feedback.model.Feedback;
import com.example.feedback.repository.FeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;
import java.util.List;

@Endpoint
public class FeedbackSoapEndpoint {

    private static final String NAMESPACE = "http://example.com/feedback";

    @Autowired
    private FeedbackRepository feedbackRepository;

    @PayloadRoot(namespace = NAMESPACE, localPart = "getFeedbackSummaryRequest")
    @ResponsePayload
    public Element getFeedbackSummary(@RequestPayload Element request) throws Exception {

        List<Feedback> list = feedbackRepository.findAll();

        int total = list.size();
        double avgRating = list.stream()
                .mapToInt(Feedback::getRating)
                .average()
                .orElse(0.0);
        String latestName    = total > 0 ? list.get(total - 1).getName()    : "N/A";
        String latestMessage = total > 0 ? list.get(total - 1).getMessage() : "N/A";

        Document doc = DocumentBuilderFactory.newInstance()
                .newDocumentBuilder().newDocument();

        Element response = doc.createElementNS(NAMESPACE, "getFeedbackSummaryResponse");

        Element count = doc.createElementNS(NAMESPACE, "totalCount");
        count.setTextContent(String.valueOf(total));

        Element avg = doc.createElementNS(NAMESPACE, "averageRating");
        avg.setTextContent(String.format("%.2f", avgRating));

        Element name = doc.createElementNS(NAMESPACE, "latestName");
        name.setTextContent(latestName);

        Element msg = doc.createElementNS(NAMESPACE, "latestMessage");
        msg.setTextContent(latestMessage);

        response.appendChild(count);
        response.appendChild(avg);
        response.appendChild(name);
        response.appendChild(msg);

        return response;
    }
}