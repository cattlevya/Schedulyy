package com.pemmob.schedulyy.data.remote.campus

import com.pemmob.schedulyy.domain.model.CampusPortal
import com.pemmob.schedulyy.domain.model.CampusSyncBundle
import com.pemmob.schedulyy.domain.model.SyncedCourseCandidate
import com.pemmob.schedulyy.domain.model.SyncedProfileCandidate
import com.pemmob.schedulyy.domain.model.SyncedTaskCandidate
import com.pemmob.schedulyy.domain.model.TaskPriority
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import java.net.URI
import java.util.Locale

object CampusWebExtractors {

    private val lenientJson = Json { ignoreUnknownKeys = true; isLenient = true }

    // Ported from Nomi's UnsoedSyncEngine: fetches Teraversa identity, /mobile/jadwal, and /mobile/riwayatkhs JSON.
    const val TERAVERSA_EXTRACTOR_JS = """
        (async function() {
            const payload = { source: "teraversa", sessionExpired: false, courses: [], tasks: [], profile: {} };
            try {
                const isAuth = !!(document.body && document.body.classList.contains('unsoed-auth'));
                const hasAuthCard = !!document.querySelector('.auth-btn-civitas, a[href*="/auth/unsoed/redirect"]');
                const path = (location.pathname || '').toLowerCase();
                if (isAuth || hasAuthCard || path.indexOf('/login') >= 0 || path === '/') {
                    payload.sessionExpired = true;
                    if (window.SchedulyyBridge) window.SchedulyyBridge.onExtracted(JSON.stringify(payload));
                    return;
                }

                const b = document.querySelector('.header .user-info .user-details h4 b');
                if (b && b.innerText) payload.profile.name = b.innerText.trim();

                const nimEl = document.querySelector('.homemhs-greeting-meta span');
                if (nimEl && nimEl.innerText) payload.profile.nim = nimEl.innerText.trim().toUpperCase();

                const ktm = document.querySelector('#card-ktm');
                const ktmText = ktm ? (ktm.textContent || '').replace(/\s+/g, ' ').trim() : '';
                if (!payload.profile.nim && ktmText) {
                    const nm = ktmText.match(/\b[A-Z]\d[A-Z]\d{6}\b/i);
                    if (nm) payload.profile.nim = nm[0].toUpperCase();
                }
                const prodiMatch = ktmText.match(/\b((?:S[123]|D[34])\s+[A-Za-z][A-Za-z\s]{2,36})(?=\s+(?:FAKULTAS|UNIVERSITAS|$|\d|[A-Z]{2,}))/i)
                    || ktmText.match(/\b((?:S[123]|D[34])\s+[A-Za-z]+(?:\s+[A-Za-z]+)?)\b/);
                if (prodiMatch) payload.profile.major = prodiMatch[1].trim();
                const emailMatch = ktmText.match(/[a-zA-Z0-9._%+-]+@(?:mhs\.)?unsoed\.ac\.id/i);
                if (emailMatch) payload.profile.email = emailMatch[0];

                const fetchDoc = async function(targetPath) {
                    try {
                        const r = await fetch(targetPath, { credentials: 'include' });
                        if (!r.ok || r.url.indexOf('/login') >= 0) return null;
                        const html = await r.text();
                        const doc = new DOMParser().parseFromString(html, 'text/html');
                        if (doc.body && doc.body.classList.contains('unsoed-auth')) return null;
                        return doc;
                    } catch (e) {
                        return null;
                    }
                };

                const docs = await Promise.all([
                    fetchDoc('/mobile/jadwal'),
                    fetchDoc('/mobile/riwayatkhs'),
                    fetchDoc('/mobile/riwayatipk')
                ]);

                const docJadwal = docs[0];
                const docKhs = docs[1];
                const docIpk = docs[2];

                if (docJadwal) {
                    const seen = {};
                    docJadwal.querySelectorAll('section.jadwal-mhs__day').forEach(function(sec) {
                        let dayLabel = sec.getAttribute('aria-label') || '';
                        const h2 = sec.querySelector('.jadwal-mhs__day-head h2');
                        if (h2 && h2.innerText) dayLabel = h2.innerText.trim();

                        sec.querySelectorAll('li.jadwal-mhs__item').forEach(function(li) {
                            const inp = li.querySelector('input[data-teranotif-kuliah], input.form-check-input');
                            const kodeEl = li.querySelector('.jadwal-mhs__kode');
                            const kelasEl = li.querySelector('.jadwal-mhs__kelas');
                            const titleEl = li.querySelector('.jadwal-mhs__item-title');
                            const pillsText = Array.from(li.querySelectorAll('.jadwal-mhs__pills span, .jadwal-mhs__pills div, .jadwal-mhs__pills')).map(function(p) {
                                return (p.textContent || '').replace(/\s+/g, ' ').trim();
                            }).join(' | ');

                            let nama = inp ? (inp.getAttribute('data-nama') || '') : '';
                            if (!nama && titleEl) {
                                const clone = titleEl.cloneNode(true);
                                clone.querySelectorAll('.jadwal-mhs__kode, .jadwal-mhs__kelas').forEach(function(el) { el.remove(); });
                                nama = (clone.textContent || '').replace(/\s+/g, ' ').trim();
                            }
                            if (!nama) return;

                            const hari = (inp ? inp.getAttribute('data-hari') : '') || dayLabel;
                            const rawJam = (inp ? inp.getAttribute('data-jam') : '') || '';
                            const timeRx = /(\d{1,2}[:.]\d{2})(?:[:.]\d{2})?\s*[-–]\s*(\d{1,2}[:.]\d{2})(?:[:.]\d{2})?/;
                            const jamMatch = rawJam.match(timeRx) || pillsText.match(timeRx);
                            const kode = (inp ? inp.getAttribute('data-kodekul') : '') || (kodeEl ? kodeEl.textContent.trim() : '');
                            const kelas = (inp ? inp.getAttribute('data-idkelas') : '') || (kelasEl ? kelasEl.textContent.trim() : '');
                            let ruang = inp ? (inp.getAttribute('data-ruang') || '') : '';
                            if (!ruang) {
                                const rm = pillsText.match(/Ruang\s+([^|]+)/i);
                                if (rm) ruang = rm[1].trim();
                            }
                            const sksMatch = pillsText.match(/(\d+)\s*SKS/i);
                            const startTime = jamMatch ? jamMatch[1].replace('.', ':') : null;
                            const endTime = jamMatch ? jamMatch[2].replace('.', ':') : null;
                            const dedup = [kode, kelas, hari, startTime, endTime, nama].join('|');
                            if (seen[dedup]) return;
                            seen[dedup] = true;

                            payload.courses.push({
                                name: nama,
                                code: kode || null,
                                classGroup: kelas || null,
                                dayName: hari || null,
                                startTime: startTime,
                                endTime: endTime,
                                room: ruang || null,
                                sks: sksMatch ? parseInt(sksMatch[1], 10) : 2
                            });
                        });
                    });
                }

                const termCodes = [];
                if (docIpk) {
                    docIpk.querySelectorAll('table tbody tr').forEach(function(tr) {
                        const td = tr.querySelector('td');
                        const txt = td ? (td.textContent || '') : '';
                        const m = txt.match(/(\d{6,9})/);
                        if (m && termCodes.indexOf(m[1]) < 0) termCodes.push(m[1]);
                    });
                }
                if (docKhs) {
                    docKhs.querySelectorAll('button[onclick*="showKHS"]').forEach(function(btn) {
                        const oc = btn.getAttribute('onclick') || '';
                        const m = oc.match(/showKHS\(['"]?(\d{6,9})['"]?\)/);
                        if (m && termCodes.indexOf(m[1]) < 0) termCodes.push(m[1]);
                    });
                }
                termCodes.sort();
                if (termCodes.length > 0) {
                    payload.profile.semester = String(termCodes.length);
                    const latestTerm = termCodes[termCodes.length - 1];
                    try {
                        const kr = await fetch('/mobile/khs/' + latestTerm, { credentials: 'include' });
                        if (kr.ok) {
                            const kj = await kr.json();
                            if (kj && Array.isArray(kj.data) && kj.data.length > 0) {
                                const it0 = kj.data[0];
                                if (it0.namamhs && !payload.profile.name) payload.profile.name = String(it0.namamhs).trim();
                                if (it0.nim && !payload.profile.nim) payload.profile.nim = String(it0.nim).trim().toUpperCase();
                                if (it0.namaprogstudi) payload.profile.major = String(it0.namaprogstudi).trim();
                                const parsedSem = parseInt(it0.semester || '0', 10);
                                if (parsedSem > 0) payload.profile.semester = String(parsedSem);
                            }
                        }
                    } catch (e) {}
                }
            } catch (e) {
                payload.error = String(e);
            }
            if (window.SchedulyyBridge) {
                window.SchedulyyBridge.onExtracted(JSON.stringify(payload));
            }
        })();
    """

    // Ported from Nomi's extractEldiruDashboard: queries Moodle AJAX timeline + calendar action events via sesskey.
    const val ELDIRU_EXTRACTOR_JS = """
        (async function() {
            const payload = { source: "eldiru", sessionExpired: false, courses: [], tasks: [], profile: {} };
            try {
                const host = (location.hostname || '').toLowerCase();
                const path = (location.pathname || '').toLowerCase();
                if (host.indexOf('kori.unsoed.ac.id') >= 0 || path.indexOf('/login') === 0) {
                    payload.sessionExpired = true;
                    if (window.SchedulyyBridge) window.SchedulyyBridge.onExtracted(JSON.stringify(payload));
                    return;
                }

                const userEl = document.querySelector('.usertext, .usermenu .userbutton, .usermenu .userfullname, .logininfo a');
                if (userEl && userEl.textContent) {
                    payload.profile.name = userEl.textContent.trim();
                }

                if (window.M && M.cfg && M.cfg.sesskey) {
                    const sesskey = encodeURIComponent(M.cfg.sesskey);
                    const nowSec = Math.floor(Date.now() / 1000) - 86400;
                    const body = JSON.stringify([
                        {
                            index: 0,
                            methodname: 'core_course_get_enrolled_courses_by_timeline_classification',
                            args: { offset: 0, limit: 24, classification: 'inprogress', sort: 'fullname' }
                        },
                        {
                            index: 1,
                            methodname: 'core_calendar_get_action_events_by_timesort',
                            args: { limitnum: 40, timesortfrom: nowSec }
                        }
                    ]);
                    const res = await fetch('/lib/ajax/service.php?sesskey=' + sesskey, {
                        method: 'POST',
                        headers: { 'Content-Type': 'application/json' },
                        body: body,
                        credentials: 'same-origin'
                    });
                    if (res.ok) {
                        const data = await res.json();
                        if (Array.isArray(data)) {
                            const cBlock = data[0];
                            const eBlock = data[1];
                            const errMsg = String((cBlock && cBlock.exception && cBlock.exception.errorcode) || (eBlock && eBlock.exception && eBlock.exception.errorcode) || '');
                            if ((cBlock && cBlock.error && /login|sesskey/i.test(errMsg)) || (eBlock && eBlock.error && /login|sesskey/i.test(errMsg))) {
                                payload.sessionExpired = true;
                                if (window.SchedulyyBridge) window.SchedulyyBridge.onExtracted(JSON.stringify(payload));
                                return;
                            }
                            const rawCourses = (cBlock && !cBlock.error && cBlock.data && Array.isArray(cBlock.data.courses))
                                ? cBlock.data.courses
                                : ((cBlock && !cBlock.error && Array.isArray(cBlock.data)) ? cBlock.data : []);
                            rawCourses.forEach(function(c) {
                                const name = c.fullname || c.shortname;
                                if (name) {
                                    payload.courses.push({ name: String(name).trim(), code: c.shortname || null });
                                }
                            });

                            const eBlock = data[1];
                            if (eBlock && !eBlock.error && eBlock.data && Array.isArray(eBlock.data.events)) {
                                eBlock.data.events.forEach(function(ev) {
                                    if (ev.name) {
                                        const desc = (ev.description || '')
                                            .replace(/<[^>]+>/g, ' ')
                                            .replace(/\s+/g, ' ')
                                            .trim();
                                        payload.tasks.push({
                                            title: String(ev.name).trim(),
                                            course: (ev.course && (ev.course.fullname || ev.course.shortname)) || null,
                                            timesort: ev.timesort || null,
                                            notes: desc ? desc.slice(0, 180) : null
                                        });
                                    }
                                });
                            }
                        }
                    }
                } else {
                    payload.sessionExpired = true;
                }

                if (payload.courses.length === 0) {
                    document.querySelectorAll('a[href*="/course/view.php?id="], .coursename, [data-region="course-content"] .multiline').forEach(function(el) {
                        const txt = (el.textContent || '').replace(/\s+/g, ' ').trim();
                        if (txt.length >= 3 && !payload.courses.some(function(x) { return x.name === txt; })) {
                            payload.courses.push({ name: txt, code: null });
                        }
                    });
                }

                if (payload.tasks.length === 0) {
                    document.querySelectorAll('[data-region="event-list-item"], .calendar_event_course, .eventlist .event').forEach(function(el) {
                        const titleEl = el.querySelector('.event-name, h6, h3, a');
                        const title = titleEl ? (titleEl.textContent || '').trim() : '';
                        if (title.length >= 3) {
                            payload.tasks.push({ title: title, course: null, timesort: null });
                        }
                    });
                }
            } catch (e) {
                payload.error = String(e);
            }
            if (window.SchedulyyBridge) {
                window.SchedulyyBridge.onExtracted(JSON.stringify(payload));
            }
        })();
    """

    const val SIA_TABLE_EXTRACTOR_JS = """
        (function() {
            const payload = { source: "sia", sessionExpired: false, courses: [], tasks: [], profile: {} };
            try {
                const bodyText = document.body ? document.body.innerText : '';
                const nimMatch = bodyText.match(/(?:NIM|NPM)\s*[:\t ]\s*([A-Z0-9]{6,16})/i);
                if (nimMatch) payload.profile.nim = nimMatch[1].trim();
                const namaMatch = bodyText.match(/Nama\s*[:\t ]\s*([^\n\r]{3,48})/i);
                if (namaMatch) payload.profile.name = namaMatch[1].trim();
                const prodiMatch = bodyText.match(/(?:Program Studi|Prodi|Jurusan)\s*[:\t ]\s*([^\n\r]{3,48})/i);
                if (prodiMatch) payload.profile.major = prodiMatch[1].trim();

                const dayRegex = /\b(senin|selasa|rabu|kamis|jumat|jum'at|sabtu|minggu)\b/i;
                const timeRegex = /(\d{1,2}[:.]\d{2})\s*(?:[-–—]|s\/?d)\s*(\d{1,2}[:.]\d{2})/i;
                const codeRegex = /\b[A-Z]{2,5}[- ]?\d{3,5}\b/;

                document.querySelectorAll('table tr').forEach(function(tr) {
                    const cells = Array.from(tr.querySelectorAll('td, th')).map(function(c) {
                        return (c.innerText || '').replace(/\s+/g, ' ').trim();
                    }).filter(Boolean);
                    if (cells.length < 2) return;

                    const rowStr = cells.join(' | ');
                    const dMatch = rowStr.match(dayRegex);
                    const tMatch = rowStr.match(timeRegex);
                    if (!dMatch && !tMatch) return;

                    let courseName = '';
                    let code = null;
                    let room = null;
                    let sks = null;

                    cells.forEach(function(cell) {
                        if (!code && codeRegex.test(cell) && cell.length <= 16) {
                            code = cell;
                        } else if (!sks && /^[1-6]$/.test(cell)) {
                            sks = parseInt(cell, 10);
                        } else if (!room && /^(?:R\.|Ruang|Lab|Gedung)/i.test(cell)) {
                            room = cell;
                        } else if (!dayRegex.test(cell) && !timeRegex.test(cell) && cell.length > courseName.length && cell.length >= 4 && !/^\d+$/.test(cell)) {
                            courseName = cell;
                        }
                    });

                    if (courseName) {
                        payload.courses.push({
                            name: courseName,
                            code: code,
                            dayName: dMatch ? dMatch[1] : null,
                            startTime: tMatch ? tMatch[1].replace('.', ':') : null,
                            endTime: tMatch ? tMatch[2].replace('.', ':') : null,
                            room: room,
                            sks: sks
                        });
                    }
                });
            } catch (e) {
                payload.error = String(e);
            }
            if (window.SchedulyyBridge) {
                window.SchedulyyBridge.onExtracted(JSON.stringify(payload));
            }
        })();
    """

    fun isEldiruLoginRedirectUrl(url: String): Boolean {
        val parsed = runCatching { URI(url) }.getOrNull() ?: return false
        val host = parsed.host?.lowercase(Locale.US).orEmpty()
        val path = parsed.path?.lowercase(Locale.US).orEmpty()
        return host == "kori.unsoed.ac.id" ||
            (host == "eldiru.unsoed.ac.id" && path.startsWith("/login"))
    }

    fun isEldiruAuthenticatedUrl(url: String): Boolean {
        val parsed = runCatching { URI(url) }.getOrNull() ?: return false
        val host = parsed.host?.lowercase(Locale.US).orEmpty()
        val path = parsed.path?.lowercase(Locale.US).orEmpty()
        return host == "eldiru.unsoed.ac.id" && !path.startsWith("/login")
    }

    fun isTeraversaHomeUrl(url: String): Boolean {
        val parsed = runCatching { URI(url) }.getOrNull() ?: return false
        val host = parsed.host?.lowercase(Locale.US).orEmpty()
        val path = parsed.path?.lowercase(Locale.US).orEmpty()
        return host == "teraversa.unsoed.ac.id" &&
            path.isNotBlank() && path != "/" &&
            !path.startsWith("/login") &&
            !path.startsWith("/auth/")
    }

    fun isInvalidDisplayName(raw: String): Boolean {
        val trimmed = raw.trim()
        if (trimmed.length < 3) return true
        if (trimmed.all { it.isDigit() }) return true
        val lower = trimmed.lowercase()
        if (listOf("@", "(", ")", ".com", ".id", "http", "/").any { lower.contains(it) }) return true
        val blocked = listOf(
            "404", "403", "500", "not found", "forbidden", "error", "login", "masuk",
            "unsoed account", "dashboard", "selamat datang", "mahasiswa unsoed",
            "contoh", "teraversa", "good morning", "good afternoon", "good evening"
        )
        return blocked.any { lower == it || (lower.contains(it) && trimmed.length <= 28) }
    }

    fun cleanDisplayName(raw: String): String {
        val collapsed = raw.trim().replace(Regex("\\s+"), " ")
        if (collapsed.isBlank() || isInvalidDisplayName(collapsed)) return ""
        return collapsed.split(" ").joinToString(" ") { part ->
            if (part.all { it.isUpperCase() || !it.isLetter() } && part.length > 2) {
                part.lowercase().replaceFirstChar { it.uppercase() }
            } else {
                part
            }
        }
    }

    fun displayNameFromUnsoedEmail(email: String): String? {
        val lower = email.trim().lowercase()
        if (!lower.contains("@unsoed.ac.id") && !lower.contains("@mhs.unsoed.ac.id")) return null
        val prefix = lower.substringBefore("@")
        val parts = prefix.split(".", "_", "-").filter { part -> part.any { it.isLetter() } }
        if (parts.isEmpty()) return null
        val formatted = parts.joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
        return formatted.takeUnless { isInvalidDisplayName(it) }
    }

    fun parseWebExtractionJson(
        portal: CampusPortal,
        rawJson: String,
        nowEpochMs: Long = System.currentTimeMillis()
    ): CampusSyncBundle {
        val root = lenientJson.parseToJsonElement(rawJson).jsonObject
        val sessionExpired = root["sessionExpired"]?.jsonPrimitive?.booleanOrNull == true
        if (sessionExpired) {
            return CampusSyncBundle(portal = portal, sessionExpired = true)
        }

        val profileObj = root["profile"] as? JsonObject
        val email = profileObj?.get("email")?.jsonPrimitive?.contentOrNull?.trim()?.ifBlank { null }
        val rawName = profileObj?.get("name")?.jsonPrimitive?.contentOrNull?.let(::cleanDisplayName)?.ifBlank { null }
        val profileName = rawName ?: email?.let(::displayNameFromUnsoedEmail)
        val profileNim = profileObj?.get("nim")?.jsonPrimitive?.contentOrNull?.trim()?.uppercase()?.ifBlank { null }
        val profileMajor = profileObj?.get("major")?.jsonPrimitive?.contentOrNull?.trim()?.ifBlank { null }
        val profileSem = profileObj?.get("semester")?.jsonPrimitive?.contentOrNull?.trim()?.ifBlank { null }

        val profile = if (profileName != null || profileNim != null || profileMajor != null || profileSem != null) {
            SyncedProfileCandidate(
                name = profileName,
                nim = profileNim,
                major = profileMajor,
                university = "Universitas Jenderal Soedirman",
                semester = profileSem
            )
        } else {
            null
        }

        val coursesArr = (root["courses"] as? JsonArray) ?: JsonArray(emptyList())
        val courses = coursesArr.mapIndexedNotNull { idx, elem ->
            val obj = elem as? JsonObject ?: return@mapIndexedNotNull null
            val name = obj["name"]?.jsonPrimitive?.contentOrNull?.trim()
            if (name.isNullOrBlank()) return@mapIndexedNotNull null
            val dayName = obj["dayName"]?.jsonPrimitive?.contentOrNull
            SyncedCourseCandidate(
                id = "web_c_$idx",
                name = name,
                code = obj["code"]?.jsonPrimitive?.contentOrNull?.trim()?.ifBlank { null },
                classGroup = obj["classGroup"]?.jsonPrimitive?.contentOrNull?.trim()?.ifBlank { null },
                dayOfWeek = mapIndonesianDayToInt(dayName),
                startTime = normalizeClock(obj["startTime"]?.jsonPrimitive?.contentOrNull),
                endTime = normalizeClock(obj["endTime"]?.jsonPrimitive?.contentOrNull),
                room = obj["room"]?.jsonPrimitive?.contentOrNull?.trim()?.ifBlank { null },
                lecturer = obj["lecturer"]?.jsonPrimitive?.contentOrNull?.trim()?.ifBlank { null },
                sks = obj["sks"]?.jsonPrimitive?.intOrNull
            )
        }

        val tasksArr = (root["tasks"] as? JsonArray) ?: JsonArray(emptyList())
        val urgentThresholdMs = 48L * 3600L * 1000L
        val tasks = tasksArr.mapIndexedNotNull { idx, elem ->
            val obj = elem as? JsonObject ?: return@mapIndexedNotNull null
            val title = obj["title"]?.jsonPrimitive?.contentOrNull?.trim()
            if (title.isNullOrBlank()) return@mapIndexedNotNull null
            val timeSortSec = obj["timesort"]?.jsonPrimitive?.longOrNull
            val deadlineMs = timeSortSec?.times(1000L)
            val isUrgent = deadlineMs != null && (deadlineMs - nowEpochMs) in 0..urgentThresholdMs
            SyncedTaskCandidate(
                id = "web_t_$idx",
                title = title,
                courseName = obj["course"]?.jsonPrimitive?.contentOrNull?.trim()?.ifBlank { null },
                deadlineEpochMs = deadlineMs,
                notes = obj["notes"]?.jsonPrimitive?.contentOrNull?.trim()?.ifBlank { null },
                priority = if (isUrgent) TaskPriority.HIGH else TaskPriority.MEDIUM
            )
        }

        return CampusSyncBundle(
            portal = portal,
            sessionExpired = false,
            profile = profile,
            courses = courses,
            tasks = tasks
        )
    }

    internal fun mapIndonesianDayToInt(dayName: String?): Int? {
        val clean = dayName?.lowercase()?.trim() ?: return null
        return when {
            clean.startsWith("sen") || clean.startsWith("mon") -> 1
            clean.startsWith("sel") || clean.startsWith("tue") -> 2
            clean.startsWith("rab") || clean.startsWith("wed") -> 3
            clean.startsWith("kam") || clean.startsWith("thu") -> 4
            clean.startsWith("jum") || clean.startsWith("fri") -> 5
            clean.startsWith("sab") || clean.startsWith("sat") -> 6
            clean.startsWith("min") || clean.startsWith("sun") -> 7
            else -> null
        }
    }

    internal fun normalizeClock(raw: String?): String? {
        val clean = raw?.trim()?.replace('.', ':') ?: return null
        val parts = clean.split(":")
        if (parts.size < 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        if (h !in 0..23 || m !in 0..59) return null
        return "%02d:%02d".format(Locale.US, h, m)
    }
}
