package com.example.bandflow.data;

import androidx.room.TypeConverter;

import com.example.bandflow.model.Genre;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Converters {

    @TypeConverter
    public static String fromGenreList(List<Genre> genres){
        if(genres == null || genres.isEmpty()){
            return "";
        }
        StringBuilder result = new StringBuilder();
        for(int i=0; i< genres.size(); i++){
            result.append(genres.get(i).name());
            if(i< genres.size() - 1){
                result.append(",");
            }
        }
        return result.toString();
    }

    @TypeConverter
    public static List<Genre> toGenreList(String value){
        List<Genre> genres = new ArrayList<>();
        if(value == null || value.isEmpty()){
            return genres;
        }
        String[] genreNames = value.split(",");
        for(String genreName : genreNames){
            genres.add(Genre.valueOf(genreName));
        }
        return genres;
    }


    @TypeConverter
    public static String fromLocalDate(LocalDate date){
        if(date == null){
            return null;
        }
        return date.toString();
    }


    @TypeConverter
    public static LocalDate toLocalDate(String value){
        if(value == null){
            return null;
        }
        return LocalDate.parse(value);
    }
}
