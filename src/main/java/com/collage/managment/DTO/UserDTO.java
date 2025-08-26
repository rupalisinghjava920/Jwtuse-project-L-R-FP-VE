package com.collage.managment.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
public class UserDTO {

        private int id;
        private String name;
        private String email;

        public UserDTO(int id,String name, String email) {
                this.id=id;
                this.name = name;
                this.email = email;
        }



}
