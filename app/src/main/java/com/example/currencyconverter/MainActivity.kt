package com.example.currencyconverter

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.currencyconverter.databinding.ActivityMainBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {

    // View Binding
    private lateinit var binding: ActivityMainBinding

    // Taux de change pour 1 EUR
    private val taux = mapOf(
        "EUR" to 1.0,
        "USD" to 1.17,
        "TND" to 3.40,
        "GBP" to 0.87,
        "JPY" to 172.50,
        "CAD" to 1.62
    )

    private var premierChiffre = true
    private var resultatAffiche = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvMontant.paintFlags =
            binding.tvMontant.paintFlags or android.graphics.Paint.UNDERLINE_TEXT_FLAG

        binding.tvResultat.paintFlags =
            binding.tvResultat.paintFlags or android.graphics.Paint.UNDERLINE_TEXT_FLAG
        // Initialisation des Spinner
        initialiserDevises()

        // Initialisation du clavier
        initialiserClavier()

        // Bouton convertir
        binding.btnConvertir.setOnClickListener {
            lancerConversion()
        }

        // Bouton inverser
        binding.btnInverser.setOnClickListener {
            inverserDevises()
        }
    }

    // Remplir les deux Spinner avec les devises
    private fun initialiserDevises() {

        val adapter = ArrayAdapter.createFromResource(
            this,
            R.array.devises,
            android.R.layout.simple_spinner_item
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        binding.spDeviseSource.adapter = adapter
        binding.spDeviseCible.adapter = adapter

        // Devises par défaut : USD vers EUR
        binding.spDeviseSource.setSelection(0)
        binding.spDeviseCible.setSelection(1)
    }

    // Initialiser les boutons numériques
    private fun initialiserClavier() {

        binding.btn0.setOnClickListener { ajouterCaractere("0") }
        binding.btn1.setOnClickListener { ajouterCaractere("1") }
        binding.btn2.setOnClickListener { ajouterCaractere("2") }
        binding.btn3.setOnClickListener { ajouterCaractere("3") }
        binding.btn4.setOnClickListener { ajouterCaractere("4") }
        binding.btn5.setOnClickListener { ajouterCaractere("5") }
        binding.btn6.setOnClickListener { ajouterCaractere("6") }
        binding.btn7.setOnClickListener { ajouterCaractere("7") }
        binding.btn8.setOnClickListener { ajouterCaractere("8") }
        binding.btn9.setOnClickListener { ajouterCaractere("9") }

        // Touche point décimal
        binding.btnPoint.setOnClickListener {
            ajouterCaractere(".")
        }

        // Touche C : effacer
        binding.btnC.setOnClickListener {
            binding.tvMontant.text = "0"
            binding.tvResultat.text = ""
            premierChiffre = true
            resultatAffiche = false
        }
    }

    // Ajouter un caractère au montant
    private fun ajouterCaractere(c: String) {

        var montantActuel = binding.tvMontant.text.toString()

        // Réinitialiser après une conversion
        if (resultatAffiche) {
            montantActuel = "0"
            binding.tvResultat.text = ""
            resultatAffiche = false
            premierChiffre = true
        }

        // Première touche saisie
        if (premierChiffre) {

            montantActuel = if (c == ".") {
                "0."
            } else {
                c
            }

            premierChiffre = false
            binding.tvMontant.text = montantActuel
            return
        }

        // Ignorer un deuxième point
        if (c == "." && montantActuel.contains(".")) {
            return
        }

        // Limite de 10 caractères
        if (montantActuel.length >= 10) {
            return
        }

        montantActuel += c

        binding.tvMontant.text = montantActuel
    }

    // Fonction de conversion avec l'euro comme devise pivot
    private fun convertir(
        montant: Double,
        source: String,
        cible: String
    ): Double {

        val tauxSource = taux[source] ?: 1.0
        val tauxCible = taux[cible] ?: 1.0

        // Conversion vers EUR
        val montantEnEuro = montant / tauxSource

        // Conversion depuis EUR vers la devise cible
        return montantEnEuro * tauxCible
    }

    // Lancer la conversion
    private fun lancerConversion() {

        val montant = binding.tvMontant.text.toString().toDoubleOrNull()

        // Vérification du montant
        if (montant == null || montant == 0.0) {

            Toast.makeText(
                this,
                getString(R.string.erreur_montant),
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val source = binding.spDeviseSource.selectedItem.toString()
        val cible = binding.spDeviseCible.selectedItem.toString()

        // Calcul du résultat
        val resultat = convertir(montant, source, cible)

        // Affichage avec deux décimales
        binding.tvResultat.text = String.format(
            Locale.US,
            "%.2f",
            resultat
        )

        resultatAffiche = true
        premierChiffre = true
    }

    // Inverser les deux devises
    private fun inverserDevises() {

        val ancienneSource = binding.spDeviseSource.selectedItemPosition
        val ancienneCible = binding.spDeviseCible.selectedItemPosition

        // Échanger les positions
        binding.spDeviseSource.setSelection(ancienneCible)
        binding.spDeviseCible.setSelection(ancienneSource)

        // Relancer la conversion si un résultat existe
        if (resultatAffiche) {
            lancerConversion()
        }
    }
}
