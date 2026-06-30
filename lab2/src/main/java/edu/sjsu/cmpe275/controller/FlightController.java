package edu.sjsu.cmpe275.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import edu.sjsu.cmpe275.model.BadRequest;
import edu.sjsu.cmpe275.model.Response;
import edu.sjsu.cmpe275.service.FlightService;


/**
 * The type Flight controller.
 */
@RestController
public class FlightController {

    @Autowired
    private FlightService flightService;

    /**
     * (11) Get a flight back as JSON.
     *
     * @param flightNumber the flight number
     * @return the flight json
     */
    @RequestMapping(value = "/flight/{flightNumber}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getFlightJson(@PathVariable("flightNumber") String flightNumber) {
        return flightService.getFlight(flightNumber);

    }

    /**
     * (12) Get a flight back as XML.
     *
     * @param flightNumber the flight number
     * @param isXml        the is xml
     * @return the flight xml
     */
    @RequestMapping(value = "/flight/{flightNumber}", method = RequestMethod.GET, params = "xml", produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<?> getFlightXml(@PathVariable("flightNumber") String flightNumber,
                                          @RequestParam(value = "xml") String isXml) {
        if (isXml.equals("true")) {
            return flightService.getFlight(flightNumber);

        } else {
            return new ResponseEntity<>(new BadRequest(new Response(400, "Xml param; found in invalid state!")),
                    HttpStatus.BAD_REQUEST);
        }

    }

    /**
     * (13) Create or update a flight.
     *
     * @param flightNumber      the flight number
     * @param price             the price
     * @param from              the from
     * @param to                the to
     * @param departureTime     the departure time
     * @param arrivalTime       the arrival time
     * @param description       the description
     * @param capacity          the capacity
     * @param model             the model
     * @param manufacturer      the manufacturer
     * @param yearOfManufacture the year of manufacture
     * @return the response entity
     */
    @RequestMapping(value = "/flight/{flightNumber}", method = RequestMethod.POST, produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<?> createOrUpdateFlight(@PathVariable("flightNumber") String flightNumber,
                                                  @RequestParam(value = "price") int price,
                                                  @RequestParam(value = "from") String from,
                                                  @RequestParam(value = "to") String to,
                                                  @RequestParam(value = "departureTime") String departureTime,
                                                  @RequestParam(value = "arrivalTime") String arrivalTime,
                                                  @RequestParam(value = "description") String description,
                                                  @RequestParam(value = "capacity") int capacity,
                                                  @RequestParam(value = "model") String model,
                                                  @RequestParam(value = "manufacturer") String manufacturer,
                                                  @RequestParam(value = "yearOfManufacture") int yearOfManufacture) {
        return flightService.createOrUpdateFlight(flightNumber, price, from, to, departureTime, arrivalTime,
                description, capacity, model, manufacturer, yearOfManufacture);

    }

    /**
     * (14) Delete a flight.
     *
     * @param flightNumber the flight number
     * @return the response entity
     */
    @RequestMapping(value = "/airline/{flightNumber}", method = RequestMethod.DELETE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> deleteFlight(@PathVariable("flightNumber") String flightNumber) {
        return flightService.deleteFlight(flightNumber);


    }


}
