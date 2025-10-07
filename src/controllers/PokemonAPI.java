package controllers;

import models.PokemonBuilder;
import models.Pokemon;
import org.json.JSONArray;
import org.json.JSONObject;
import views.PokemonView;

import javax.imageio.ImageIO;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.*;
import java.util.ArrayList;
import java.util.Scanner;

import static java.awt.image.BufferedImage.TYPE_INT_RGB;

public class PokemonAPI {
    PokemonView view;

    public PokemonAPI(PokemonView view){
        this.view = view;

        view.attachGetPokeListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String name = view.getPokeName();
                System.out.println(name);

                if(name.isEmpty()){
                    view.displayError("You must enter a Pokemon name!");
                    return;
                }

                try {
                    Pokemon pokemon = getPokemon(name);
                    view.setPokeView(pokemon);
                } catch (RuntimeException ex){
                    System.err.println(ex);
                    view.displayError("Unable to find Pokemon. Try again!");
                }
            }
        });
    }

    private Pokemon getPokemon(String name) throws RuntimeException{
        URL url = null;
        StringBuilder jsonString = null;
        try {
            url = new URI("https://pokeapi.co/api/v2/pokemon/" + name).toURL();
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.connect();

            if (conn.getResponseCode() != 200){
                throw new RuntimeException("POKEMEON NOT FOUND");
            }

            jsonString = new StringBuilder();
            Scanner scanner = new Scanner(url.openStream());

            while(scanner.hasNext()){
                jsonString.append(scanner.nextLine());
            }

            scanner.close();


        }catch (Exception e){
            throw new RuntimeException(e);
        }
        JSONObject obj = new JSONObject(jsonString.toString());
        PokemonBuilder pokemon = new PokemonBuilder()
                .setName(obj.getString("name"))
                .setTypes(getTypes(obj))
                .setAbilities(getAbilities(obj))
                .setMoves(getMoves(obj))
                .setImage(getImage(obj));

        return pokemon.createPokemon();
    }

    private ArrayList<String> getTypes(JSONObject obj){
        ArrayList<String> typeList = new ArrayList<>();

        // BUILD AN ARRAY LIST OF TYPES FROM THE PROVIDED OBJECT
        JSONArray types = obj.getJSONArray("types");
        for (int i = 0; i < types.length(); i++) {
            String type = types.getJSONObject(i)
                    .getJSONObject("type")
                    .getString("name");

            typeList.add(type);
        }

        return typeList;
    }

    private ArrayList<String> getMoves(JSONObject obj){
        ArrayList<String> moveList = new ArrayList<>();

        // BUILD AN ARRAY LIST OF MOVES FROM THE PROVIDED OBJECT
        JSONArray types = obj.getJSONArray("moves");
        for (int i = 0; i < types.length(); i++) {
            String type = types.getJSONObject(i)
                    .getJSONObject("move")
                    .getString("name");

            moveList.add(type);
        }

        return moveList;
    }

    private ArrayList<String> getAbilities(JSONObject obj){
        ArrayList<String> abilityList = new ArrayList<>();

        // BUILD AN ARRAY LIST OF ABILITIES FROM THE PROVIDED OBJECT
        JSONArray types = obj.getJSONArray("abilities");
        for (int i = 0; i < types.length(); i++) {
            String type = types.getJSONObject(i)
                    .getJSONObject("ability")
                    .getString("name");

            abilityList.add(type);
        }

        return abilityList;
    }

    private BufferedImage getImage(JSONObject obj){
        String imageURL = obj.getJSONObject("sprites")
                .getString("front_default");
        URL url = null;
        try{
            url = new URI(imageURL).toURL();
            return ImageIO.read(url);
        }catch(IOException | URISyntaxException e){
            throw new RuntimeException(e);
        }
    }
}
