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
import edu.sjsu.cmpe275.service.PassengerService;

/**
 * The type Passenger controller.
 */
@RestController
@RequestMapping(value = "/passenger")
public class PassengerController {

    @Autowired
    private PassengerService passengerService;

    /**
     * (1) Get a passenger back as JSON
     *
     * @param id the id
     * @return the passenger json
     */
    @RequestMapping(value = "/{id}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getPassengerJson(@PathVariable("id") String id) {
        return passengerService.getPassenger(id);

    }

    /**
     * (2) Get a passenger back as XML.
     *
     * @param id    the id
     * @param isXml the is xml
     * @return the person xml
     */
    @RequestMapping(value = "/{id}", method = RequestMethod.GET, params = "xml", produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<?> getPersonXml(@PathVariable("id") String id, @RequestParam(value = "xml") String isXml) {
        if (isXml.equals("true")) {
            return passengerService.getPassenger(id);

        } else {
            return new ResponseEntity<>(new BadRequest(new Response(400, "Xml param; found in invalid state!")),
                    HttpStatus.BAD_REQUEST);
        }

    }

    /**
     * (3) Create a passenger.
     *
     * @param firstname the firstname
     * @param lastname  the lastname
     * @param age       the age
     * @param gender    the gender
     * @param phone     the phone
     * @return the response entity
     */
    @RequestMapping(method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> createPassenger(@RequestParam(value = "firstname") String firstname,
                                             @RequestParam(value = "lastname") String lastname,
                                             @RequestParam(value = "age") int age,
                                             @RequestParam(value = "gender") String gender,
                                             @RequestParam(value = "phone") String phone) {
        return passengerService.createPassenger(firstname, lastname, age, gender, phone);

    }

    /**
     * (4) Update a passenger.
     *
     * @param id        the id
     * @param firstname the firstname
     * @param lastname  the lastname
     * @param age       the age
     * @param gender    the gender
     * @param phone     the phone
     * @return the response entity
     */
    @RequestMapping(value = "/{id}", method = RequestMethod.PUT, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> updatePassenger(@PathVariable("id") String id, @RequestParam(value = "firstname") String firstname,
                                             @RequestParam(value = "lastname") String lastname,
                                             @RequestParam(value = "age") int age,
                                             @RequestParam(value = "gender") String gender,
                                             @RequestParam(value = "phone") String phone) {
        return passengerService.updatePassenger(id, firstname, lastname, age, gender, phone);

    }

    /**
     * (5) Delete a passenger.
     *
     * @param id the id
     * @return the response entity
     */
    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> deletePassenger(@PathVariable("id") String id) {
        return passengerService.deletePassenger(id);

    }


}
