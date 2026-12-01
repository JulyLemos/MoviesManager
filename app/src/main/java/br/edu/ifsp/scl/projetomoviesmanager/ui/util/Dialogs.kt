package br.edu.ifsp.scl.projetomoviesmanager.ui.util

import androidx.fragment.app.Fragment
import br.edu.ifsp.scl.projetomoviesmanager.R
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText

fun Fragment.showAddGenreDialog(onConfirm: (String) -> Unit) {
    val view = layoutInflater.inflate(R.layout.dialog_add_genre, null)
    val input = view.findViewById<TextInputEditText>(R.id.edit_genre_name)
    MaterialAlertDialogBuilder(requireContext())
        .setTitle(R.string.dialog_new_genre_title)
        .setView(view)
        .setPositiveButton(R.string.action_add) { _, _ ->
            onConfirm(input.text?.toString().orEmpty().trim())
        }
        .setNegativeButton(R.string.action_cancel, null)
        .show()
}

fun Fragment.showConfirmDeleteDialog(message: String, onConfirm: () -> Unit) {
    MaterialAlertDialogBuilder(requireContext())
        .setTitle(R.string.dialog_delete_title)
        .setMessage(message)
        .setPositiveButton(R.string.action_delete) { _, _ -> onConfirm() }
        .setNegativeButton(R.string.action_cancel, null)
        .show()
}