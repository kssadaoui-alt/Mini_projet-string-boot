package com.example.sge.service;

import com.example.sge.Repositories.NoteRepository;
import com.example.sge.dto.BulletinDTO;
import com.example.sge.model.Etudiant;
import com.example.sge.model.Note;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoteServiceImpl implements NoteService {

    @Autowired
    private NoteRepository noteRepository;

    // =========================
    // AJOUTER NOTE
    // =========================
    @Override
    public Note ajouterNote(Note note) {

        return noteRepository.save(note);
    }

    // =========================
    // NOTES PAR ETUDIANT
    // =========================
    @Override
    public List<Note> listerParEtudiant(Long etudiantId) {

        return noteRepository.findByEtudiantId(etudiantId);
    }

    // =========================
    // NOTES PAR MODULE
    // =========================
    @Override
    public List<Note> listerParModule(Long moduleId) {

        return noteRepository.findByModuleId(moduleId);
    }

    // =========================
    // CALCULER MOYENNE
    // =========================
    @Override
    public Double calculerMoyenne(Long etudiantId) {

        List<Note> notes =
                noteRepository.findByEtudiantId(etudiantId);

        return notes.stream()
                .mapToDouble(Note::getValeur)
                .average()
                .orElse(0.0);
    }

    // =========================
    // MODIFIER NOTE
    // =========================
    @Override
    public Note modifier(Long id, Note note) {

        Note ancienneNote =
                noteRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException("Note introuvable"));

        ancienneNote.setValeur(note.getValeur());
        ancienneNote.setEtudiant(note.getEtudiant());
        ancienneNote.setModule(note.getModule());

        return noteRepository.save(ancienneNote);
    }

    // =========================
    // SUPPRIMER NOTE
    // =========================
    @Override
    public void supprimer(Long id) {

        noteRepository.deleteById(id);
    }

    // =========================
    // GENERER BULLETIN
    // =========================
    @Override
    public BulletinDTO genererBulletin(Etudiant etudiant) {

        List<Note> notes =
                noteRepository.findByEtudiant(etudiant);

        double moyenne = notes.stream()
                .mapToDouble(Note::getValeur)
                .average()
                .orElse(0.0);

        BulletinDTO bulletin = new BulletinDTO();

        bulletin.setEtudiant(etudiant);
        bulletin.setNotes(notes);
        bulletin.setMoyenne(moyenne);

        // ADMISSION
        bulletin.setAdmis(moyenne >= 10);

        return bulletin;
    }
}