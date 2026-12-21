extends PanelContainer



func _on_quit_button_pressed() -> void:
	get_tree().quit()


func _on_debug_scene_btn_pressed() -> void:
	get_tree().change_scene_to_file(Global.scenes[Global.Scenes.DEBUG])
