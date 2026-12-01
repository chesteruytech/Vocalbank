from django.contrib import admin
from django.urls import path
from app import views

urlpatterns = [
    path('', views.title_screen, name='title'),
    path('dashboard/', views.dashboard, name='dashboard'),
    path('dlsu_ccinfom/', admin.site.urls),

    # Concert Model (keep your existing view function names)
    path('concerts/', views.concerts, name='C'),
    path('concerts/modify/<int:concertid>', views.update_concert, name='UC'),
    path('concerts/remove/<int:concertid>', views.delete_concert, name='DC'),

    # Producer Model
    path('producers/', views.producers, name='P'),
    path('producers/modify/<int:producerid>', views.update_producer, name='UP'),
    path('producers/remove/<int:producerid>', views.delete_producer, name='DP'),
    path('reports/producer-activity/', views.producer_activity_report, name='PAR'),

    # Song Model
    path('songs/', views.songs, name='S'),
    path('songs/modify/<int:songid>', views.update_song, name='US'),
    path('songs/remove/<int:songid>', views.delete_song, name='DS'),

    # Setlist Model
    path('setlist/', views.setlist, name='CS'),
    path('setlist/modify/<int:concertid>/<int:songid>', views.update_setlist, name='UCS'),
    path('setlist/remove/<int:concertid>/<int:songid>', views.delete_setlist, name='DCS'),

    # VOCALOID Model
    path('vocaloid/', views.vocaloid, name='V'),
    path('vocaloid/modify/<int:vocaloid>', views.update_vocaloid, name='UV'),
    path('vocaloid/remove/<int:vocaloid>', views.delete_vocaloid, name='DV'),
    path('reports/vocaloid-usage/', views.vocaloid_usage_report, name='VUR'),
]