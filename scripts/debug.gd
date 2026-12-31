extends Control



func _on_back_btn_pressed() -> void:
	get_tree().change_scene_to_file(Global.scenes[Global.Scenes.MAIN])


func _on_note_test_button_pressed() -> void:
	get_tree().change_scene_to_file.call_deferred(Global.scenes[Global.Scenes.NOTETEST])
