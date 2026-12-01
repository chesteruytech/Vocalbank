from django.db import models
from enum import Enum

# Create your models here.
class Concert(models.Model):
    concertid = models.AutoField(primary_key=True)
    name = models.CharField(max_length=100)
    date = models.DateField()
    description = models.TextField()
    leg = models.CharField(max_length=100)
    city = models.CharField(max_length=100)
    venue = models.CharField(max_length=150)
    class Meta:
        db_table = "concert"

class Producer(models.Model):
    producerid = models.AutoField(primary_key=True)
    name = models.CharField(max_length=50)
    alias = models.CharField(max_length=100, null=True, blank=True)
    country = models.CharField(max_length=50)
    debutyear = models.IntegerField()
    isactive = models.BooleanField(default=True)
    class Meta:
        db_table = "producer"
        managed = False

class Setlist(models.Model):
    pk = models.CompositePrimaryKey('concertid', 'songid')
    concertid = models.ForeignKey('Concert', on_delete=models.DO_NOTHING, db_column='concertid')
    songid = models.ForeignKey('Song', on_delete=models.DO_NOTHING, db_column='songid')
    set = models.CharField(max_length=1)
    track = models.IntegerField()
    class Meta:
        db_table = "setlist"

class Song(models.Model):
    songid = models.AutoField(primary_key=True)
    vocaloid = models.ForeignKey('VOCALOID', on_delete=models.DO_NOTHING, db_column='vocaloid')
    producer = models.ForeignKey('Producer', on_delete=models.DO_NOTHING, db_column='producerid')
    title = models.CharField(max_length=100)
    releasedate = models.DateField()
    album = models.CharField(max_length=100, null=True, blank=True)
    length = models.TimeField()
    url = models.CharField(max_length=255, null=True, blank=True)
    class Meta:
        db_table = "song"
        managed = False

class VOCALOIDGender(Enum):
    c = "Chimera"
    f = "Female"
    m = "Male"

class VOCALOID(models.Model):
    vocaloid = models.AutoField(primary_key=True)
    name = models.CharField(max_length=20)
    company = models.CharField(max_length=50)
    language = models.CharField(max_length=75)
    releaseDate = models.DateField()

    class Gender(models.TextChoices):
        Chimera = "Chimera"
        Female = "Female"
        Male = "Male"

    gender = models.CharField(choices=Gender.choices, max_length=10)

    class Meta:
        db_table = "vocaloid"