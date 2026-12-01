from django.shortcuts import render, redirect, get_object_or_404
from django.http import HttpResponse, JsonResponse
from django.db import connection, IntegrityError
from django.db.models import Q
from django.contrib import messages
from .models import Concert, Producer, Setlist, Song, VOCALOID
from datetime import date, datetime

# Create your views here.
def maintenance(request):
    return HttpResponse("This is a CCINFOM project. Vocalbank DB Application Project under maintenance.")

def concerts(request):
    if request.method == "POST":
        data = request.POST
        name = data.get('name')
        date = data.get('date')
        description = data.get('description')
        leg = data.get('leg')
        city = data.get('city')
        venue = data.get('venue')

        Concert.objects.create(name=name, date=date, description=description, leg=leg, city=city, venue=venue)
        return redirect('C')

    queryset = Concert.objects.all()
    search = request.GET.get('search', '').strip()
    if search:
        if search.isdigit():
            queryset = queryset.filter(Q(producerid=int(search)) | Q(name__icontains=search))
        else:
            queryset = queryset.filter(name__icontains=search)

    context = {'concerts': queryset,
               'search': search}
    return render(request, 'app/concerts.html', context)

def update_concert(request, concertid):
    u_concert = get_object_or_404(Concert, pk=concertid)
    if request.method == "POST":
        data = request.POST
        u_concert.name = data.get('name')
        u_concert.date = data.get('date')
        u_concert.description = data.get('description')
        u_concert.leg = data.get('leg')
        u_concert.city = data.get('city')
        u_concert.venue = data.get('venue')
        u_concert.save()
        return redirect('C')

    return render(request, 'app/concert_form.html', {'u_concert': u_concert})

def delete_concert(request, concertid):
    d_concert = get_object_or_404(Concert, pk=concertid)
    d_concert.delete()
    return redirect('C')

def concert_performance_report(request):
    try:
        year = int(request.GET.get("year"))
    except (TypeError, ValueError):
        return JsonResponse({"error": "Provide a valid year."}, status=400)

    if not 2000 <= year <= datetime.now().year + 1:
        return JsonResponse({"error": "Year must be 2000–present."}, status=400)

    sql = """SELECT p.producerid, p.name, p.alias, COUNT(DISTINCT c.concertid) AS concerts_held, COUNT(*) AS setlist_entries
             FROM concert c
             JOIN setlist cs ON c.concertid = cs.concertid
             JOIN song s ON cs.songid = s.songid
             JOIN producer p ON s.producerid = p.producerid
             WHERE c.date >= %s AND c.date < %s
             GROUP BY p.producerid, p.name, p.alias
             ORDER BY p.name"""

    with connection.cursor() as cursor:
        cursor.execute(sql, [date(year, 1, 1), date(year + 1, 1, 1)])
        columns = [column[0] for column in cursor.description]
        results = [dict(zip(columns, row)) for row in cursor.fetchall()]

    return JsonResponse({"year": year, "results": results})

def producers(request):
    if request.method == "POST":
        Producer.objects.create(
            name=request.POST.get('name'),
            alias=request.POST.get('alias') or None,
            country=request.POST.get('country'),
            debutyear=request.POST.get('debutyear'),
            isactive=request.POST.get('isactive') == 'on',
        )
        return redirect('P')

    queryset = Producer.objects.all().order_by('producerid')
    search = request.GET.get('search', '').strip()
    status = request.GET.get('status', '')
    if search:
        if search.isdigit():
            queryset = queryset.filter(Q(producerid=int(search)) | Q(name__icontains=search))
        else:
            queryset = queryset.filter(name__icontains=search)
    if status == 'active':
        queryset = queryset.filter(isactive=True)
    elif status == 'inactive':
        queryset = queryset.filter(isactive=False)

    return render(request, 'app/producers.html',
                  {'producers': queryset, 'search': search, 'status': status})


def update_producer(request, producerid):
    producer = get_object_or_404(Producer, pk=producerid)
    if request.method == "POST":
        producer.name = request.POST.get('name')
        producer.alias = request.POST.get('alias') or None
        producer.country = request.POST.get('country')
        producer.debutyear = request.POST.get('debutyear')
        producer.isactive = request.POST.get('isactive') == 'on'
        producer.save()
        return redirect('P')
    return render(request, 'app/producer_form.html', {'producer': producer})


def delete_producer(request, producerid):
    producer = get_object_or_404(Producer, pk=producerid)
    if request.method == "POST":
        try:
            producer.delete()
        except IntegrityError:
            messages.error(request, "Can't delete: this producer still has songs.")
    return redirect('P')


def producer_activity_report(request):
    try:
        year, month = int(request.GET["year"]), int(request.GET["month"])
    except (KeyError, ValueError):
        return JsonResponse({"error": "Provide valid year and month integers."}, status=400)

    if not 1000 <= year <= 9999 or not 1 <= month <= 12:
        return JsonResponse({"error": "Year must be 1000–9999 and month 1–12."}, status=400)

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

def setlist(request):
    if request.method == "POST":
        data = request.POST
        concertid = data.get('concertid')
        songid = data.get('songid')
        set = data.get('set')
        track = data.get('track')

        Setlist.objects.create(concertid=concertid, songid=songid, set=set, track=track)
        return redirect('CS')

    queryset = Setlist.objects.select_related('concertid', 'songid').order_by('track')
    search = request.GET.get('search', '').strip()
    concert = request.GET.get('concert', '')
    if search:
        if search.isdigit():
            queryset = queryset.filter(Q(songid=int(search)) | Q(title__icontains=search))
        else:
            queryset = queryset.filter(title__icontains=search)
    if concert:
        queryset = queryset.filter(concertid=concert)

    context = {'setlist': queryset,
               'search': search,
               'concert': concert,
               'concerts': Concert.objects.all().order_by('name'),
               'songs': Song.objects.all().order_by('title')}
    return render(request, 'app/setlist.html', context)

def update_setlist(request, concertid, songid):
    exist = Setlist.objects.filter(concertid=concertid, songid=songid)
    u_setlist = get_object_or_404(exist)

    if request.method == "POST":
        data = request.POST
        exist.update(
            concertid = data.get('concertid'),
            songid = data.get('songid'),
            set = data.get('set'),
            track = data.get('track')
        )
        return redirect('CS')

    context = {'setlist': u_setlist,
               'concerts': Concert.objects.all().order_by('name'),
               'songs': Song.objects.all().order_by('title')}
    return render(request, 'app/setlist_form.html', context)

def delete_setlist(request, concertid, songid):
    exist = Setlist.objects.filter(concertid=concertid, songid=songid)
    d_setlist = get_object_or_404(exist)
    d_setlist.delete()
    return redirect('CS')

def songs(request):
    # ADD
    if request.method == "POST":
        Song.objects.create(
            vocaloid_id=request.POST.get('vocaloid'),
            producer_id=request.POST.get('producer'),
            title=request.POST.get('title'),
            releasedate=request.POST.get('releasedate'),
            album=request.POST.get('album') or None,
            length=request.POST.get('length'),
            url=request.POST.get('url') or None,
        )
        return redirect('S')

    queryset = Song.objects.select_related('producer', 'vocaloid').order_by('songid')
    search = request.GET.get('search', '').strip()
    producer_filter = request.GET.get('producer', '')
    if search:
        if search.isdigit():
            queryset = queryset.filter(Q(songid=int(search)) | Q(title__icontains=search))
        else:
            queryset = queryset.filter(title__icontains=search)
    if producer_filter:
        queryset = queryset.filter(producer_id=producer_filter)

    return render(request, 'app/songs.html', {
        'songs': queryset,
        'search': search,
        'producer_filter': producer_filter,
        'producers': Producer.objects.all().order_by('name'),
        'vocaloids': VOCALOID.objects.all().order_by('name'),
    })

def update_song(request, songid):
    song = get_object_or_404(Song, pk=songid)
    if request.method == "POST":
        song.vocaloid_id = request.POST.get('vocaloid')
        song.producer_id = request.POST.get('producer')
        song.title = request.POST.get('title')
        song.releasedate = request.POST.get('releasedate')
        song.album = request.POST.get('album') or None
        song.length = request.POST.get('length')
        song.url = request.POST.get('url') or None
        song.save()
        return redirect('S')
    return render(request, 'app/song_form.html', {
        'song': song,
        'producers': Producer.objects.all().order_by('name'),
        'vocaloids': VOCALOID.objects.all().order_by('name'),
    })

def delete_song(request, songid):
    song = get_object_or_404(Song, pk=songid)
    if request.method == "POST":
        try:
            song.delete()
        except IntegrityError:
            messages.error(request, "Can't delete: this song is used in a setlist.")
    return redirect('S')

def vocaloid(request):
    if request.method == "POST":
        data = request.POST
        name = data.get('name')
        company = data.get('company')
        language = data.get('language')
        release_date = data.get('releaseDate')
        gender = data.get('gender')

        VOCALOID.objects.create(name=name, company=company, language=language, release_date=release_date, gender=gender)
        return redirect('V')

    queryset = VOCALOID.objects.all()
    search = request.GET.get('search', '').strip()
    company = request.GET.get('company', '')
    if search:
        if search.isdigit():
            queryset = queryset.filter(Q(producerid=int(search)) | Q(name__icontains=search))
        else:
            queryset = queryset.filter(name__icontains=search)
    if company:
        queryset = queryset.filter(company=company)

    context = {'vocaloid': queryset,
               'search': search,
               'company': company}
    return render(request, 'app/vocaloid.html', context)

def update_vocaloid(request, vocaloid):
    u_vocaloid = get_object_or_404(VOCALOID, pk=vocaloid)
    if request.method == "POST":
        data = request.POST
        u_vocaloid.name = data.get('name')
        u_vocaloid.company = data.get('company')
        u_vocaloid.language = data.get('language')
        u_vocaloid.release_date = data.get('releaseDate')
        u_vocaloid.gender = data.get('gender')
        u_vocaloid.save()
        return redirect('V')

    return render(request, 'app/vocaloid_form.html', {'vocaloid': u_vocaloid})

def delete_vocaloid(request, vocaloid):
    d_vocaloid = get_object_or_404(VOCALOID, pk=vocaloid)
    d_vocaloid.delete()
    return redirect('V')

def vocaloid_usage_report(request):
    try:
        year = int(request.GET.get("year"))
    except (TypeError, ValueError):
        return JsonResponse({"error": "Provide valid year integers."}, status=400)

    if not 2000 <= year <= 2030:
        return JsonResponse({"error": "Year must be 2000–2030."}, status=400)

    sql = """SELECT v.vocaloid, v.name, COUNT(s.songid) AS songs_released
             FROM vocaloid v
             LEFT JOIN song s ON v.vocaloid = s.vocaloid AND s.releasedate >= %s AND s.releasedate < %s
             GROUP BY v.vocaloid, v.name
             ORDER BY v.vocaloid"""

    with connection.cursor() as cursor:
        cursor.execute(sql, [f"{year}-01-01", f"{year + 1}-01-01"])
        columns = [column[0] for column in cursor.description]
        results = [dict(zip(columns, row)) for row in cursor.fetchall()]

    return JsonResponse({"year": year, "results": results})