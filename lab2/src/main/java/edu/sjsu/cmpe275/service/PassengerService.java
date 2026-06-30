package edu.sjsu.cmpe275.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import edu.sjsu.cmpe275.model.BadRequest;
import edu.sjsu.cmpe275.model.Flight;
import edu.sjsu.cmpe275.model.Passenger;
import edu.sjsu.cmpe275.model.Reservation;
import edu.sjsu.cmpe275.model.Response;
import edu.sjsu.cmpe275.repository.FlightRepository;
import edu.sjsu.cmpe275.repository.PassengerRepository;

@Service
public class PassengerService {

    private final PassengerRepository passengerRepository;
    private final FlightRepository flightRepository;

    public PassengerService(PassengerRepository passengerRepository, FlightRepository flightRepository) {
        this.passengerRepository = passengerRepository;
        this.flightRepository = flightRepository;
    }

    public ResponseEntity<?> getPassenger(String id) {
        Passenger passenger = passengerRepository.findOne(id);
        if (passenger == null) {
            return new ResponseEntity<>(new BadRequest(new Response(404, "Sorry, the requested passenger with id " + id + " does not exist")), HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(passenger, HttpStatus.OK);
    }

    public ResponseEntity<?> createPassenger(String firstname, String lastname, int age, String gender, String phone) {
        try {
            Passenger passenger = passengerRepository.save(new Passenger(firstname, lastname, age, gender, phone));
            return new ResponseEntity<>(passenger, HttpStatus.OK);
        } catch (DataIntegrityViolationException ex) {
            return new ResponseEntity<>(new BadRequest(new Response(400, "another passenger with the same number already exists")), HttpStatus.BAD_REQUEST);
        }
    }

    public ResponseEntity<?> updatePassenger(String id, String firstname, String lastname, int age, String gender, String phone) {
        List<Reservation> reservations = new ArrayList<>();
        Passenger passengerObj = passengerRepository.findOne(id);
        if (passengerObj != null) {
            reservations = passengerObj.getReservations();
        }

        Passenger passenger = new Passenger(firstname, lastname, age, gender, phone);
        passenger.setId(id);
        passenger.setReservations(reservations);

        try {
            Passenger passengerObjFromDb = passengerRepository.save(passenger);
            return new ResponseEntity<>(passengerObjFromDb, HttpStatus.OK);
        } catch (DataIntegrityViolationException ex) {
            return new ResponseEntity<>(new Response(400, "another passenger with the same number already exists"), HttpStatus.BAD_REQUEST);
        }
    }

    @Transactional
    public ResponseEntity<?> deletePassenger(String id) {
        Passenger passenger = passengerRepository.findOne(id);
        if (passenger == null) {
            return new ResponseEntity<>(new Response(404, "Passenger with id " + id + " does not exist"), HttpStatus.NOT_FOUND);
        }

        List<Flight> flights = new ArrayList<>();
        for (Reservation reservation : passenger.getReservations()) {
            List<Flight> passengerFlights = reservation.getFlights();
            for (Flight flight : passengerFlights) {
                flight.incrementSeatsLeftByOne();
            }
            flights.addAll(passengerFlights);
        }

        flightRepository.save(flights);
        passengerRepository.delete(id);
        return new ResponseEntity<>(new Response(200, "Passenger with id " + id + " is deleted successfully"), HttpStatus.OK);
    }
}
