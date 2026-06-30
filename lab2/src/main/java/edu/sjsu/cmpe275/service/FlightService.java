package edu.sjsu.cmpe275.service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import org.joda.time.Interval;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import edu.sjsu.cmpe275.model.BadRequest;
import edu.sjsu.cmpe275.model.Flight;
import edu.sjsu.cmpe275.model.Passenger;
import edu.sjsu.cmpe275.model.PassengerLtdInfo;
import edu.sjsu.cmpe275.model.Plane;
import edu.sjsu.cmpe275.model.Reservation;
import edu.sjsu.cmpe275.model.Response;
import edu.sjsu.cmpe275.repository.FlightRepository;
import edu.sjsu.cmpe275.utils.DateTimeUtil;
import edu.sjsu.cmpe275.utils.IntervalStartComparator;

@Service
public class FlightService {

    private final FlightRepository flightRepository;

    public FlightService(FlightRepository flightRepository) {
        this.flightRepository = flightRepository;
    }

    public ResponseEntity<?> getFlight(String flightNumber) {
        Flight flight = flightRepository.findOne(flightNumber);
        if (flight == null) {
            return new ResponseEntity<>(new BadRequest(new Response(404, "Sorry, the requested flight with number " + flightNumber + " does not exist")), HttpStatus.NOT_FOUND);
        }

        List<PassengerLtdInfo> passengers = new ArrayList<>();
        for (Reservation reservation : flight.getReservations()) {
            passengers.add(new PassengerLtdInfo(reservation.getPassengerFKey()));
        }
        flight.setPassengers(passengers);
        return new ResponseEntity<>(flight, HttpStatus.OK);
    }

    public ResponseEntity<?> createOrUpdateFlight(String flightNumber, int price, String from, String to,
                                                  String departureTime, String arrivalTime, String description,
                                                  int capacity, String model, String manufacturer,
                                                  int yearOfManufacture) {
        Flight flight = flightRepository.findOne(flightNumber);
        int seatsLeft = capacity;

        if (arrivalTime.equals(departureTime)) {
            return new ResponseEntity<>(new BadRequest(new Response(400, "Arrival and Departure Time can't be same!")), HttpStatus.BAD_REQUEST);
        }

        if (capacity < 0) {
            return new ResponseEntity<>(new BadRequest(new Response(400, "Capacity can't be negative value!")), HttpStatus.BAD_REQUEST);
        }

        if (flight != null && capacity < flight.getReservations().size()) {
            return new ResponseEntity<>(new BadRequest(new Response(400, "New capacity can't be less than the reservations for that flight!")), HttpStatus.BAD_REQUEST);
        }

        if (flight != null) {
            seatsLeft = capacity - flight.getReservations().size();
            List<Interval> intervals = new ArrayList<>();

            for (Reservation reservation : flight.getReservations()) {
                Passenger passenger = reservation.getPassengerFKey();
                List<Reservation> passengerReservations = passenger.getReservations();
                for (Reservation passengerReservation : passengerReservations) {
                    for (Flight passengerFlight : passengerReservation.getFlights()) {
                        try {
                            Date departureDateTime = parseFlightDate(passengerFlight.getDepartureTime());
                            Date arrivalDateTime = parseFlightDate(passengerFlight.getArrivalTime());
                            intervals.add(new Interval(departureDateTime.getTime(), arrivalDateTime.getTime()));
                        } catch (ParseException ex) {
                            return new ResponseEntity<>(new BadRequest(new Response(500, "Invalid Date Format!")), HttpStatus.BAD_REQUEST);
                        }
                    }
                }
            }

            Collections.sort(intervals, new IntervalStartComparator());
            if (DateTimeUtil.isOverlapping(intervals)) {
                return new ResponseEntity<>(new BadRequest(new Response(400, "Passenger will have overlapping flight time!")), HttpStatus.BAD_REQUEST);
            }
        }

        Flight flightObjFromDb = flightRepository.save(new Flight(flightNumber, price, from, to, departureTime,
                arrivalTime, description, seatsLeft, new Plane(capacity, model, manufacturer, yearOfManufacture)));
        return new ResponseEntity<>(flightObjFromDb, HttpStatus.OK);
    }

    public ResponseEntity<?> deleteFlight(String flightNumber) {
        Flight flight = flightRepository.findOne(flightNumber);
        if (flight == null) {
            return new ResponseEntity<>(new BadRequest(new Response(404, "Flight with number " + flightNumber + " does not exist")), HttpStatus.NOT_FOUND);
        }

        if (!flight.getReservations().isEmpty()) {
            return new ResponseEntity<>(new BadRequest(new Response(400, "Flight with number " + flightNumber + " has one or more reservation")), HttpStatus.BAD_REQUEST);
        }

        flightRepository.delete(flightNumber);
        return new ResponseEntity<>(new Response(200, "Flight with number " + flightNumber + " is deleted successfully"), HttpStatus.OK);
    }

    private Date parseFlightDate(String value) throws ParseException {
        return new SimpleDateFormat("yyyy-MM-dd-hh", Locale.US).parse(value);
    }
}
