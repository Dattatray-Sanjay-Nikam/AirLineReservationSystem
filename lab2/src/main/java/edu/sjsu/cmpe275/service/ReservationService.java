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
import org.springframework.transaction.annotation.Transactional;

import edu.sjsu.cmpe275.model.BadRequest;
import edu.sjsu.cmpe275.model.Flight;
import edu.sjsu.cmpe275.model.Passenger;
import edu.sjsu.cmpe275.model.PassengerLtdInfo;
import edu.sjsu.cmpe275.model.Reservation;
import edu.sjsu.cmpe275.model.Reservations;
import edu.sjsu.cmpe275.model.Response;
import edu.sjsu.cmpe275.repository.FlightRepository;
import edu.sjsu.cmpe275.repository.PassengerRepository;
import edu.sjsu.cmpe275.repository.ReservationRepository;
import edu.sjsu.cmpe275.utils.DateTimeUtil;
import edu.sjsu.cmpe275.utils.IntervalStartComparator;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final PassengerRepository passengerRepository;
    private final FlightRepository flightRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              PassengerRepository passengerRepository,
                              FlightRepository flightRepository) {
        this.reservationRepository = reservationRepository;
        this.passengerRepository = passengerRepository;
        this.flightRepository = flightRepository;
    }

    public ResponseEntity<?> getReservation(String number) {
        Reservation reservation = reservationRepository.findOne(number);
        if (reservation == null) {
            return new ResponseEntity<>(new BadRequest(new Response(404, "Reservation with number " + number + " does not exist")), HttpStatus.NOT_FOUND);
        }

        Passenger passenger = passengerRepository.getPassengerByOrderNo(reservation.getOrderNumber());
        reservation.setPassenger(new PassengerLtdInfo(passenger));
        return new ResponseEntity<>(reservation, HttpStatus.OK);
    }

    @Transactional
    public ResponseEntity<?> createReservation(String passengerId, List<String> flightNumbers) {
        Passenger passenger = passengerRepository.findOne(passengerId);
        if (passenger == null) {
            return new ResponseEntity<>(new BadRequest(new Response(404, "Passenger with id " + passengerId + " does not exist")), HttpStatus.NOT_FOUND);
        }

        List<Flight> flights = new ArrayList<>();
        List<Interval> intervals = new ArrayList<>();
        int price = 0;
        Iterable<Flight> iFlights = flightRepository.findAll(flightNumbers);
        int loopCount = 0;

        for (Flight flight : iFlights) {
            price += flight.getPrice();
            try {
                Date departureDateTime = parseFlightDate(flight.getDepartureTime());
                Date arrivalDateTime = parseFlightDate(flight.getArrivalTime());
                intervals.add(new Interval(departureDateTime.getTime(), arrivalDateTime.getTime()));
            } catch (ParseException ex) {
                return new ResponseEntity<>(new BadRequest(new Response(500, "Invalid Date Format!")), HttpStatus.BAD_REQUEST);
            }

            if (flight.decrementSeatsLeftByOne()) {
                return new ResponseEntity<>(new BadRequest(new Response(400, "The total amount of passengers can not exceed the capacity of the reserved plane.")), HttpStatus.BAD_REQUEST);
            }

            flights.add(flight);
            loopCount++;
        }

        if (loopCount != flightNumbers.size()) {
            return new ResponseEntity<>(new BadRequest(new Response(404, "Flight/Flights not found!")), HttpStatus.NOT_FOUND);
        }

        List<Flight> passengerPreviousFlights = new ArrayList<>();
        for (Reservation reservation : passenger.getReservations()) {
            passengerPreviousFlights.addAll(reservation.getFlights());
        }

        for (Flight flight : passengerPreviousFlights) {
            try {
                Date departureDateTime = parseFlightDate(flight.getDepartureTime());
                Date arrivalDateTime = parseFlightDate(flight.getArrivalTime());
                intervals.add(new Interval(departureDateTime.getTime(), arrivalDateTime.getTime()));
            } catch (ParseException ex) {
                return new ResponseEntity<>(new BadRequest(new Response(500, "Invalid Date Format!")), HttpStatus.BAD_REQUEST);
            }
        }

        Collections.sort(intervals, new IntervalStartComparator());
        if (DateTimeUtil.isOverlapping(intervals)) {
            return new ResponseEntity<>(new BadRequest(new Response(400, "Time-Overlap is not allowed!")), HttpStatus.BAD_REQUEST);
        }

        Reservation reservation = reservationRepository.save(new Reservation(price, passenger, flights));
        flightRepository.save(flights);

        if (reservation == null) {
            return new ResponseEntity<>(new BadRequest(new Response(500, "Internal Server Error!")), HttpStatus.INTERNAL_SERVER_ERROR);
        }

        reservation.setPassenger(new PassengerLtdInfo(passenger));
        return new ResponseEntity<>(reservation, HttpStatus.OK);
    }

    @Transactional
    public ResponseEntity<?> updateReservation(String number, List<String> flightsAdded, List<String> flightsRemoved) {
        Reservation reservation = reservationRepository.findOne(number);
        if (reservation == null) {
            return new ResponseEntity<>(new BadRequest(new Response(404, "Reservation with number " + number + " does not exist")), HttpStatus.NOT_FOUND);
        }

        if (flightsAdded != null && flightsAdded.isEmpty()) {
            return new ResponseEntity<>(new BadRequest(new Response(400, "flightsAdded list cannot be empty, if param exists")), HttpStatus.BAD_REQUEST);
        }

        if (flightsRemoved != null && flightsRemoved.isEmpty()) {
            return new ResponseEntity<>(new BadRequest(new Response(400, "flightsRemoved list cannot be empty, if param exists")), HttpStatus.BAD_REQUEST);
        }

        List<Flight> flights = reservation.getFlights();
        List<Flight> removedFlights = new ArrayList<>();
        List<Flight> addedFlights = new ArrayList<>();
        int price = reservation.getPrice();

        if (flightsRemoved != null) {
            for (String flightNumber : flightsRemoved) {
                for (Flight flight : new ArrayList<>(flights)) {
                    if (flightNumber.equals(flight.getFlightNumber())) {
                        price -= flight.getPrice();
                        flights.remove(flight);
                        flight.incrementSeatsLeftByOne();
                        removedFlights.add(flight);
                        break;
                    }
                }
            }
            flightRepository.save(removedFlights);
        }

        int loopCount = 0;
        if (flightsAdded != null) {
            List<Interval> intervals = new ArrayList<>();
            Iterable<Flight> iFlights = flightRepository.findAll(flightsAdded);

            for (Flight flight : iFlights) {
                price += flight.getPrice();
                try {
                    Date departureDateTime = parseFlightDate(flight.getDepartureTime());
                    Date arrivalDateTime = parseFlightDate(flight.getArrivalTime());
                    intervals.add(new Interval(departureDateTime.getTime(), arrivalDateTime.getTime()));
                } catch (ParseException ex) {
                    return new ResponseEntity<>(new BadRequest(new Response(500, "Invalid Date Format!")), HttpStatus.BAD_REQUEST);
                }

                if (flight.decrementSeatsLeftByOne()) {
                    return new ResponseEntity<>(new BadRequest(new Response(400, "The total amount of passengers can not exceed the capacity of the reserved plane.")), HttpStatus.BAD_REQUEST);
                }

                addedFlights.add(flight);
                loopCount++;
            }

            if (loopCount != flightsAdded.size()) {
                return new ResponseEntity<>(new BadRequest(new Response(404, "Flight/Flights not found!")), HttpStatus.NOT_FOUND);
            }

            List<Flight> passengerPreviousFlights = new ArrayList<>();
            for (Reservation eachReservation : reservation.getPassengerFKey().getReservations()) {
                passengerPreviousFlights.addAll(eachReservation.getFlights());
            }

            for (Flight flight : passengerPreviousFlights) {
                try {
                    Date departureDateTime = parseFlightDate(flight.getDepartureTime());
                    Date arrivalDateTime = parseFlightDate(flight.getArrivalTime());
                    intervals.add(new Interval(departureDateTime.getTime(), arrivalDateTime.getTime()));
                } catch (ParseException ex) {
                    return new ResponseEntity<>(new BadRequest(new Response(500, "Invalid Date Format!")), HttpStatus.BAD_REQUEST);
                }
            }

            Collections.sort(intervals, new IntervalStartComparator());
            if (DateTimeUtil.isOverlapping(intervals)) {
                return new ResponseEntity<>(new BadRequest(new Response(400, "Time-Overlap is not allowed!")), HttpStatus.BAD_REQUEST);
            }

            flights.addAll(addedFlights);
            flightRepository.save(addedFlights);
        }

        reservation.setFlights(flights);
        reservation.setPrice(price);
        Reservation reservationObjFromDb = reservationRepository.save(reservation);
        Passenger passenger = passengerRepository.getPassengerByOrderNo(reservationObjFromDb.getOrderNumber());
        reservationObjFromDb.setPassenger(new PassengerLtdInfo(passenger));
        return new ResponseEntity<>(reservationObjFromDb, HttpStatus.OK);
    }

    public ResponseEntity<?> searchReservation(String passengerId, String from, String to, String flightNumber) {
        if (passengerId == null && from == null && to == null && flightNumber == null) {
            return new ResponseEntity<>(new BadRequest(new Response(400, "Atleast one parameter must be present!")), HttpStatus.BAD_REQUEST);
        }

        List<Reservation> reservations = reservationRepository.searchForReservations(passengerId, from, to, flightNumber);
        for (Reservation reservation : reservations) {
            Passenger passenger = passengerRepository.getPassengerByOrderNo(reservation.getOrderNumber());
            reservation.setPassenger(new PassengerLtdInfo(passenger));
        }

        return new ResponseEntity<>(new Reservations(reservations), HttpStatus.OK);
    }

    @Transactional
    public ResponseEntity<?> deleteReservation(String number) {
        Reservation reservation = reservationRepository.findOne(number);
        if (reservation == null) {
            return new ResponseEntity<>(new Response(404, "Reservation with number " + number + " does not exist"), HttpStatus.NOT_FOUND);
        }

        Passenger passenger = reservation.getPassengerFKey();
        passenger.getReservations().remove(reservation);
        passengerRepository.save(passenger);

        List<Flight> flights = reservation.getFlights();
        for (Flight flight : flights) {
            flight.incrementSeatsLeftByOne();
        }
        flightRepository.save(flights);

        reservationRepository.delete(number);
        return new ResponseEntity<>(new BadRequest(new Response(200, "Reservation with number " + number + " is deleted successfully")), HttpStatus.OK);
    }

    private Date parseFlightDate(String value) throws ParseException {
        return new SimpleDateFormat("yyyy-MM-dd-hh", Locale.US).parse(value);
    }
}
