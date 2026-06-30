package edu.sjsu.cmpe275.controller;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import edu.sjsu.cmpe275.service.ReservationService;

/**
 * The type Reservation controller.
 */
@RestController
@RequestMapping(value = "/reservation")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    /**
     * (6) Get a reservation back as JSON.
     *
     * @param number the number
     * @return the reservation
     */
    @RequestMapping(value = "/{number}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getReservation(@PathVariable("number") String number) {
        return reservationService.getReservation(number);

    }

    /**
     * (7) Make a reservation.
     *
     * @param passengerId   the passenger id
     * @param flightNumbers the flight numbers
     * @return the response entity
     */
    @RequestMapping(method = RequestMethod.POST, params = {"passengerId", "flightLists"},
            produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<?> createReservation(@RequestParam(value = "passengerId") String passengerId,
                                               @RequestParam(value = "flightLists") List<String> flightNumbers) {
        return reservationService.createReservation(passengerId, flightNumbers);

    }

    /**
     * (8) Update a reservation.
     *
     * @param number         the number
     * @param flightsAdded   the flights added
     * @param flightsRemoved the flights removed
     * @return the response entity
     */
    @RequestMapping(value = "/{number}", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> updatePassenger(@PathVariable("number") String number,
                                             @RequestParam(value = "flightsAdded", required = false) List<String> flightsAdded,
                                             @RequestParam(value = "flightsRemoved", required = false) List<String> flightsRemoved) {
        return reservationService.updateReservation(number, flightsAdded, flightsRemoved);

    }

    /**
     * (9) Search for reservations.
     *
     * @param passengerId  the passenger id
     * @param from         the from
     * @param to           the to
     * @param flightNumber the flight number
     * @return the response entity
     */
    @RequestMapping(method = RequestMethod.GET, produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<?> searchReservation(@RequestParam(value = "passengerId", required = false) String passengerId,
                                               @RequestParam(value = "from", required = false) String from,
                                               @RequestParam(value = "to", required = false) String to,
                                               @RequestParam(value = "flightNumber", required = false) String flightNumber) {
        return reservationService.searchReservation(passengerId, from, to, flightNumber);

    }

    /**
     * (10) Cancel a reservation.
     *
     * @param number the number
     * @return the response entity
     */
    @RequestMapping(value = "/{number}", method = RequestMethod.DELETE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> deleteReservation(@PathVariable("number") String number) {
        return reservationService.deleteReservation(number);

    }

}
