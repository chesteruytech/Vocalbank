import json
from django.contrib import messages
from django.db import IntegrityError, connection
from django.db.models import Q
from django.http import HttpResponse, JsonResponse
from django.shortcuts import get_object_or_404, redirect, render

from .models import AppUser, Concert, Producer, Setlist, Song, VOCALOID


def maintenance(request):
    return HttpResponse(
        "This is a CCINFOM project. Vocalbank DB Application Project under maintenance."
    )


def title_screen(request):
    return render(request, 'app/login.html')


def dashboard(request):
    context = {
        "counts": {
            "producers": Producer.objects.count(),
            "vocaloids": VOCALOID.objects.count(),
            "songs": Song.objects.count(),
            "concerts": Concert.objects.count(),
            "setlists": Setlist.objects.count(),
        }
    }
    return render(request, "app/dashboard.html", context)


def dashboard(request):
    if not request.session.get("userid"):
        return redirect("login")

    context = {
        "userid": request.session.get("userid"),
        "username": request.session.get("username"),
        "counts": {
            "producers": Producer.objects.count(),
            "vocaloids": VOCALOID.objects.count(),
            "songs": Song.objects.count(),
            "concerts": Concert.objects.count(),
            "setlists": Setlist.objects.count(),
        },
    }
    return render(request, "app/dashboard.html", context)


# --- PRODUCERS ---
def producers(request):
    if request.method == "POST":
        Producer.objects.create(
            name=request.POST.get("name"),
            alias=request.POST.get("alias") or None,
            country=request.POST.get("country"),
            debutyear=request.POST.get("debutyear"),
            isactive=request.POST.get("isactive") == "on",
        )
        return redirect("P")

    queryset = Producer.objects.all().order_by("producerid")
    search = request.GET.get("search", "").strip()
    status = request.GET.get("status", "")
    if search:
        if search.isdigit():
            queryset = queryset.filter(
                Q(producerid=int(search)) | Q(name__icontains=search)
            )
        else:
            queryset = queryset.filter(name__icontains=search)
    if status == "active":
        queryset = queryset.filter(isactive=True)
    elif status == "inactive":
        queryset = queryset.filter(isactive=False)

    return render(
        request,
        "app/producers.html",
        {"producers": queryset, "search": search, "status": status},
    )


def update_producer(request, producerid):
    producer = get_object_or_404(Producer, pk=producerid)
    if request.method == "POST":
        producer.name = request.POST.get("name")
        producer.alias = request.POST.get("alias") or None
        producer.country = request.POST.get("country")
        producer.debutyear = request.POST.get("debutyear")
        producer.isactive = request.POST.get("isactive") == "on"
        producer.save()
        return redirect("P")
    return render(request, "app/producer_form.html", {"producer": producer})


def delete_producer(request, producerid):
    producer = get_object_or_404(Producer, pk=producerid)
    if request.method == "POST":
        try:
            producer.delete()
        except IntegrityError:
            messages.error(request, "Can't delete: this producer still has songs.")
    return redirect("P")


def producer_activity_report(request):
    try:
        year, month = int(request.GET["year"]), int(request.GET["month"])
    except (KeyError, ValueError):
        return JsonResponse(
            {"error": "Provide valid year and month integers."}, status=400
        )

    if not 1000 <= year <= 9999 or not 1 <= month <= 12:
        return JsonResponse(
            {"error": "Year must be 1000–9999 and month 1–12."}, status=400
        )

    sql = """
        SELECT p.producerid, p.name, p.isactive, COUNT(s.songid) AS songs_released
        FROM producer p
        LEFT JOIN song s ON s.producerid = p.producerid
            AND YEAR(s.releasedate) = %s AND MONTH(s.releasedate) = %s
        GROUP BY p.producerid, p.name, p.isactive
        ORDER BY p.name, p.producerid
    """
    with connection.cursor() as cursor:
        cursor.execute(sql, [year, month])
        columns = [column[0] for column in cursor.description]
        results = [dict(zip(columns, row)) for row in cursor.fetchall()]

    return JsonResponse({"year": year, "month": month, "results": results})


# --- VOCALOIDS ---
def vocaloid(request):
    if request.method == "POST":
        data = request.POST
        VOCALOID.objects.create(
            name=data.get("name"),
            company=data.get("company") or None,
            language=data.get("language"),
            releasedate=data.get("releaseDate") or data.get("releasedate"),
            gender=data.get("gender"),
        )
        return redirect("V")

    queryset = VOCALOID.objects.all().order_by("vocaloid")
    search = request.GET.get("search", "").strip()
    company = request.GET.get("company", "")
    if search:
        if search.isdigit():
            queryset = queryset.filter(
                Q(vocaloid=int(search)) | Q(name__icontains=search)
            )
        else:
            queryset = queryset.filter(name__icontains=search)
    if company:
        queryset = queryset.filter(company=company)

    return render(
        request,
        "app/vocaloid.html",
        {"vocaloid": queryset, "search": search, "company": company},
    )


def update_vocaloid(request, vocaloid):
    u_vocaloid = get_object_or_404(VOCALOID, pk=vocaloid)
    if request.method == "POST":
        data = request.POST
        u_vocaloid.name = data.get("name")
        u_vocaloid.company = data.get("company") or None
        u_vocaloid.language = data.get("language")
        u_vocaloid.releasedate = data.get("releaseDate") or data.get("releasedate")
        u_vocaloid.gender = data.get("gender")
        u_vocaloid.save()
        return redirect("V")

    return render(request, "app/vocaloid_form.html", {"vocaloid": u_vocaloid})


def delete_vocaloid(request, vocaloid):
    d_vocaloid = get_object_or_404(VOCALOID, pk=vocaloid)
    if request.method == "POST":
        try:
            d_vocaloid.delete()
        except IntegrityError:
            messages.error(request, "Can't delete: this vocaloid still has songs.")
    return redirect("V")


def vocaloid_usage_report(request):
    rows = None
    year = request.GET.get("year")
    if year:
        with connection.cursor() as cursor:
            cursor.execute(
                """
                SELECT v.vocaloid, v.name, COUNT(s.songid) AS songs_released
                FROM vocaloid v
                JOIN song s ON v.vocaloid = s.vocaloid
                WHERE YEAR(s.releasedate) = %s
                GROUP BY v.vocaloid, v.name
                ORDER BY v.vocaloid
                """,
                [year],
            )
            rows = cursor.fetchall()
    return render(request, "app/vocaloid_report.html", {"rows": rows, "year": year})


# --- SONGS ---
def songs(request):
    if request.method == "POST":
        Song.objects.create(
            vocaloid_id=request.POST.get("vocaloid"),
            producer_id=request.POST.get("producer"),
            title=request.POST.get("title"),
            releasedate=request.POST.get("releasedate"),
            album=request.POST.get("album") or None,
            length=request.POST.get("length"),
            url=request.POST.get("url") or None,
        )
        return redirect("S")

    queryset = Song.objects.select_related("producer", "vocaloid").order_by("songid")
    search = request.GET.get("search", "").strip()
    producer_filter = request.GET.get("producer", "")
    if search:
        if search.isdigit():
            queryset = queryset.filter(
                Q(songid=int(search)) | Q(title__icontains=search)
            )
        else:
            queryset = queryset.filter(title__icontains=search)
    if producer_filter:
        queryset = queryset.filter(producer_id=producer_filter)

    return render(
        request,
        "app/songs.html",
        {
            "songs": queryset,
            "search": search,
            "producer_filter": producer_filter,
            "producers": Producer.objects.all().order_by("name"),
            "vocaloids": VOCALOID.objects.all().order_by("name"),
        },
    )


def update_song(request, songid):
    song = get_object_or_404(Song, pk=songid)
    if request.method == "POST":
        song.vocaloid_id = request.POST.get("vocaloid")
        song.producer_id = request.POST.get("producer")
        song.title = request.POST.get("title")
        song.releasedate = request.POST.get("releasedate")
        song.album = request.POST.get("album") or None
        song.length = request.POST.get("length")
        song.url = request.POST.get("url") or None
        song.save()
        return redirect("S")
    return render(
        request,
        "app/song_form.html",
        {
            "song": song,
            "producers": Producer.objects.all().order_by("name"),
            "vocaloids": VOCALOID.objects.all().order_by("name"),
        },
    )


def delete_song(request, songid):
    song = get_object_or_404(Song, pk=songid)
    if request.method == "POST":
        try:
            song.delete()
        except IntegrityError:
            messages.error(request, "Can't delete: this song is used in a setlist.")
    return redirect("S")


# --- CONCERTS ---
def concert(request):
    if not request.session.get("userid"):
        return redirect("login")

    if request.method == "POST":
        Concert.objects.create(
            name=request.POST.get("name"),
            date=request.POST.get("date"),
            description=request.POST.get("description") or None,
            leg=request.POST.get("leg") or None,
            city=request.POST.get("city"),
            venue=request.POST.get("venue"),
        )
        messages.success(request, "CONCERT RECORD ADDED TO DATABASE.")
        return redirect("C")

    queryset = Concert.objects.all().order_by("concertid")
    search = request.GET.get("search", "").strip()
    if search:
        if search.isdigit():
            queryset = queryset.filter(
                Q(concertid=int(search)) | Q(name__icontains=search)
            )
        else:
            queryset = queryset.filter(name__icontains=search)

    return render(
        request, "app/concerts.html", {"concerts": queryset, "search": search}
    )


def update_concert(request, concertid):
    if not request.session.get("userid"):
        return redirect("login")

    c = get_object_or_404(Concert, pk=concertid)
    if request.method == "POST":
        c.name = request.POST.get("name")
        c.date = request.POST.get("date")
        c.description = request.POST.get("description") or None
        c.leg = request.POST.get("leg") or None
        c.city = request.POST.get("city")
        c.venue = request.POST.get("venue")
        c.save()
        messages.success(request, f"CONCERT #{c.concertid} UPDATED.")
        return redirect("C")
    return render(request, "app/concert_form.html", {"concert": c})


def delete_concert(request, concertid):
    if not request.session.get("userid"):
        return redirect("login")

    c = get_object_or_404(Concert, pk=concertid)
    if request.method == "POST":
        try:
            c.delete()
            messages.success(request, f"CONCERT #{concertid} REMOVED.")
        except IntegrityError:
            messages.error(request, "CAN'T DELETE: THIS CONCERT HAS SONGS IN A SETLIST.")
    return redirect("C")


# --- SETLISTS ---
def setlist(request):
    if request.method == "POST":
        data = request.POST
        Setlist.objects.create(
            concertid_id=data.get("concertid"),
            songid_id=data.get("songid"),
            set=data.get("set"),
            track=data.get("track"),
        )
        return redirect("CS")

    queryset = Setlist.objects.select_related("concertid", "songid").order_by("track")
    search = request.GET.get("search", "").strip()
    concert_filter = request.GET.get("concert", "")
    if search:
        if search.isdigit():
            queryset = queryset.filter(
                Q(songid_id=int(search)) | Q(songid__title__icontains=search)
            )
        else:
            queryset = queryset.filter(songid__title__icontains=search)
    if concert_filter:
        queryset = queryset.filter(concertid_id=concert_filter)

    context = {
        "setlist": queryset,
        "search": search,
        "concert": concert_filter,
        "concerts": Concert.objects.all().order_by("name"),
        "songs": Song.objects.all().order_by("title"),
    }
    return render(request, "app/setlist.html", context)


def update_setlist(request, concertid, songid):
    exist = Setlist.objects.filter(concertid_id=concertid, songid_id=songid)
    u_setlist = get_object_or_404(exist)

    if request.method == "POST":
        data = request.POST
        exist.update(
            concertid_id=data.get("concertid"),
            songid_id=data.get("songid"),
            set=data.get("set"),
            track=data.get("track"),
        )
        return redirect("CS")

    context = {
        "setlist": u_setlist,
        "concerts": Concert.objects.all().order_by("name"),
        "songs": Song.objects.all().order_by("title"),
    }
    return render(request, "app/setlist_form.html", context)


def delete_setlist(request, concertid, songid):
    exist = Setlist.objects.filter(concertid_id=concertid, songid_id=songid)
    d_setlist = get_object_or_404(exist)
    if request.method == "POST":
        d_setlist.delete()
    return redirect("CS")