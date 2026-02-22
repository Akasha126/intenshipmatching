import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class ApiServer {

    public static void start() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Candidate routes
        server.createContext("/api/candidate/register", new CandidateRegisterHandler());
        server.createContext("/api/candidate/login", new CandidateLoginHandler());
        server.createContext("/api/candidate/update", new CandidateUpdateHandler());
        server.createContext("/api/candidate/profile", new CandidateProfileByEmailHandler());

        // Job routes
        server.createContext("/api/jobs/recommend", new JobRecommendHandler());
        server.createContext("/api/jobs/myapplications", new MyApplicationsHandler());
        server.createContext("/api/jobs/apply", new JobApplyHandler());
        server.createContext("/api/jobs", new JobsHandler());

        // Company routes
        server.createContext("/api/company/register", new CompanyRegisterHandler());
        server.createContext("/api/company/login", new CompanyLoginHandler());
        server.createContext("/api/company/update", new CompanyUpdateHandler());
        server.createContext("/api/company/profile", new CompanyProfileByEmailHandler());
        server.createContext("/api/company/jobs/applicants", new ApplicantsHandler());
        server.createContext("/api/company/jobs/post", new PostJobHandler());
        server.createContext("/api/company/jobs/edit", new EditJobHandler());
        server.createContext("/api/company/jobs/delete", new DeleteJobHandler());
        server.createContext("/api/company/jobs", new CompanyJobsHandler());

        // Company list (for registration hints)
        server.createContext("/api/companies", new CompanyListHandler());

        // Serve frontend files
        server.createContext("/", new StaticFileHandler());

        server.setExecutor(null);
        server.start();
        System.out.println("\n✅ Web server started! Open http://localhost:8080 in your browser.");
    }

    // ─── Helpers ────────────────────────────────────────────────────────────────

    static String readBody(HttpExchange ex) throws IOException {
        return new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    static void sendJson(HttpExchange ex, int code, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json");
        ex.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().add("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS");
        ex.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
        ex.sendResponseHeaders(code, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.getResponseBody().close();
    }

    static void handleOptions(HttpExchange ex) throws IOException {
        ex.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        ex.getResponseHeaders().add("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS");
        ex.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
        ex.sendResponseHeaders(204, -1);
        ex.getResponseBody().close();
    }

    static String getParam(HttpExchange ex, String key) {
        String query = ex.getRequestURI().getQuery();
        if (query == null)
            return null;
        for (String part : query.split("&")) {
            String[] kv = part.split("=", 2);
            if (kv.length == 2 && kv[0].equals(key))
                return kv[1];
        }
        return null;
    }

    // Simple JSON helpers
    static String str(String v) {
        return v == null ? "null" : "\"" + v.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    static String candidateJson(Candidate c) {
        return "{\"id\":" + c.getId()
                + ",\"name\":" + str(c.getName())
                + ",\"email\":" + str(c.getEmail())
                + ",\"phone\":" + str(c.getPhone())
                + ",\"adhar\":" + str(c.getAdhar())
                + ",\"school\":" + str(c.getSchool())
                + ",\"college\":" + str(c.getCollege())
                + ",\"cgpa\":" + c.getCgpa()
                + ",\"hobbies\":" + str(c.getHobbies())
                + ",\"description\":" + str(c.getDescription())
                + ",\"interestedArea\":" + str(c.getInterestedArea())
                + ",\"specialization\":" + str(c.getSpecialization())
                + ",\"position\":" + str(c.getPosition())
                + ",\"education\":" + str(c.getEducation())
                + ",\"locationType\":" + str(c.getLocationType())
                + ",\"passOutYear\":" + c.getPassOutYear()
                + ",\"language\":" + str(c.getLanguage())
                + ",\"score\":" + c.getScore()
                + "}";
    }

    static String jobJson(Job j) {
        return "{\"jobId\":" + j.getJobId()
                + ",\"title\":" + str(j.getTitle())
                + ",\"companyId\":" + j.getCompanyId()
                + ",\"requiredSkills\":" + str(j.getRequiredSkills())
                + ",\"stipend\":" + j.getStipend()
                + ",\"timePeriod\":" + str(j.getTimePeriod())
                + ",\"area\":" + str(j.getArea())
                + "}";
    }

    static String companyJson(Company c) {
        return "{\"id\":" + c.getId()
                + ",\"name\":" + str(c.getName())
                + ",\"email\":" + str(c.getEmail())
                + ",\"contact\":" + str(c.getContact())
                + ",\"companyCode\":" + str(c.getCompanyCode())
                + "}";
    }

    static String parseField(String json, String key) {
        String search = "\"" + key + "\":";
        int idx = json.indexOf(search);
        if (idx == -1)
            return "";
        idx += search.length();
        while (idx < json.length() && (json.charAt(idx) == ' '))
            idx++;
        if (json.charAt(idx) == '"') {
            int end = json.indexOf('"', idx + 1);
            return json.substring(idx + 1, end);
        } else {
            int end = idx;
            while (end < json.length() && json.charAt(end) != ',' && json.charAt(end) != '}')
                end++;
            return json.substring(idx, end).trim();
        }
    }

    // ─── Handlers ───────────────────────────────────────────────────────────────

    static class CandidateRegisterHandler implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            if (ex.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                handleOptions(ex);
                return;
            }
            try {
                String body = readBody(ex);
                Candidate c = new Candidate();
                c.setName(parseField(body, "name"));
                c.setEmail(parseField(body, "email"));
                c.setPassword(parseField(body, "password"));
                c.setPhone(parseField(body, "phone"));
                c.setAdhar(parseField(body, "adhar"));
                c.setSchool(parseField(body, "school"));
                c.setCollege(parseField(body, "college"));
                c.setCgpa(Double.parseDouble(parseField(body, "cgpa")));
                c.setHobbies(parseField(body, "hobbies"));
                c.setDescription(parseField(body, "description"));
                c.setInterestedArea(parseField(body, "interestedArea"));
                c.setSpecialization(parseField(body, "specialization"));
                c.setPosition(parseField(body, "position"));
                c.setEducation(parseField(body, "education"));
                c.setLocationType(parseField(body, "locationType"));
                c.setPassOutYear(Integer.parseInt(parseField(body, "passOutYear")));
                c.setLanguage(parseField(body, "language"));
                boolean ok = DatabaseManager.registerCandidate(c);
                sendJson(ex, ok ? 200 : 400, ok ? "{\"success\":true}"
                        : "{\"success\":false,\"message\":\"Email or Aadhar already exists\"}");
            } catch (Exception e) {
                sendJson(ex, 500, "{\"success\":false,\"message\":\"" + e.getMessage() + "\"}");
            }
        }
    }

    static class CandidateLoginHandler implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            if (ex.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                handleOptions(ex);
                return;
            }
            try {
                String body = readBody(ex);
                String email = parseField(body, "email");
                String pass = parseField(body, "password");
                Candidate c = DatabaseManager.checkCandidateLogin(email, pass);
                if (c != null)
                    sendJson(ex, 200, candidateJson(c));
                else
                    sendJson(ex, 401, "{\"success\":false,\"message\":\"Invalid credentials\"}");
            } catch (Exception e) {
                sendJson(ex, 500, "{\"success\":false,\"message\":\"" + e.getMessage() + "\"}");
            }
        }
    }

    static class CandidateUpdateHandler implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            if (ex.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                handleOptions(ex);
                return;
            }
            try {
                String body = readBody(ex);
                Candidate c = new Candidate();
                c.setId(Integer.parseInt(parseField(body, "id")));
                c.setName(parseField(body, "name"));
                c.setPhone(parseField(body, "phone"));
                c.setSchool(parseField(body, "school"));
                c.setCollege(parseField(body, "college"));
                c.setCgpa(Double.parseDouble(parseField(body, "cgpa")));
                c.setHobbies(parseField(body, "hobbies"));
                c.setDescription(parseField(body, "description"));
                c.setInterestedArea(parseField(body, "interestedArea"));
                c.setSpecialization(parseField(body, "specialization"));
                c.setPosition(parseField(body, "position"));
                c.setEducation(parseField(body, "education"));
                c.setLocationType(parseField(body, "locationType"));
                c.setPassOutYear(Integer.parseInt(parseField(body, "passOutYear")));
                c.setLanguage(parseField(body, "language"));
                boolean ok = DatabaseManager.updateCandidateProfile(c);
                sendJson(ex, ok ? 200 : 400, ok ? "{\"success\":true}" : "{\"success\":false}");
            } catch (Exception e) {
                sendJson(ex, 500, "{\"success\":false,\"message\":\"" + e.getMessage() + "\"}");
            }
        }
    }

    static class JobsHandler implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            if (ex.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                handleOptions(ex);
                return;
            }
            List<Job> jobs = DatabaseManager.getJobs();
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < jobs.size(); i++) {
                sb.append(jobJson(jobs.get(i)));
                if (i < jobs.size() - 1)
                    sb.append(",");
            }
            sb.append("]");
            sendJson(ex, 200, sb.toString());
        }
    }

    static class JobRecommendHandler implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            if (ex.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                handleOptions(ex);
                return;
            }
            try {
                String idStr = getParam(ex, "candidateId");
                int candidateId = Integer.parseInt(idStr);
                Candidate c = DatabaseManager.getCandidateById(candidateId);
                if (c == null) {
                    sendJson(ex, 404, "[]");
                    return;
                }
                List<MatchResult> results = MatchEngine.getRecommendations(c);
                StringBuilder sb = new StringBuilder("[");
                for (int i = 0; i < results.size(); i++) {
                    MatchResult r = results.get(i);
                    sb.append("{\"job\":").append(jobJson(r.getJob()))
                            .append(",\"score\":").append(r.getScore()).append("}");
                    if (i < results.size() - 1)
                        sb.append(",");
                }
                sb.append("]");
                sendJson(ex, 200, sb.toString());
            } catch (Exception e) {
                sendJson(ex, 500, "[]");
            }
        }
    }

    static class JobApplyHandler implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            if (ex.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                handleOptions(ex);
                return;
            }
            try {
                String body = readBody(ex);
                int jobId = Integer.parseInt(parseField(body, "jobId"));
                int candidateId = Integer.parseInt(parseField(body, "candidateId"));
                boolean ok = DatabaseManager.applyToJob(jobId, candidateId);
                sendJson(ex, ok ? 200 : 400, ok ? "{\"success\":true}"
                        : "{\"success\":false,\"message\":\"Already applied or invalid job\"}");
            } catch (Exception e) {
                sendJson(ex, 500, "{\"success\":false,\"message\":\"" + e.getMessage() + "\"}");
            }
        }
    }

    static class MyApplicationsHandler implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            if (ex.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                handleOptions(ex);
                return;
            }
            try {
                int candidateId = Integer.parseInt(getParam(ex, "candidateId"));
                List<Job> jobs = DatabaseManager.getMyApplications(candidateId);
                StringBuilder sb = new StringBuilder("[");
                for (int i = 0; i < jobs.size(); i++) {
                    sb.append(jobJson(jobs.get(i)));
                    if (i < jobs.size() - 1)
                        sb.append(",");
                }
                sb.append("]");
                sendJson(ex, 200, sb.toString());
            } catch (Exception e) {
                sendJson(ex, 500, "[]");
            }
        }
    }

    static class CompanyRegisterHandler implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            if (ex.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                handleOptions(ex);
                return;
            }
            try {
                String body = readBody(ex);
                String code = parseField(body, "companyCode");
                if (!CompanyAPIManager.checkCompanyExists(code)) {
                    sendJson(ex, 400, "{\"success\":false,\"message\":\"Invalid company code\"}");
                    return;
                }
                Company c = new Company();
                c.setName(parseField(body, "name"));
                c.setEmail(parseField(body, "email"));
                c.setPassword(parseField(body, "password"));
                c.setContact(parseField(body, "contact"));
                c.setCompanyCode(code);
                boolean ok = DatabaseManager.registerCompany(c);
                sendJson(ex, ok ? 200 : 400, ok ? "{\"success\":true}"
                        : "{\"success\":false,\"message\":\"Email or company code already registered\"}");
            } catch (Exception e) {
                sendJson(ex, 500, "{\"success\":false,\"message\":\"" + e.getMessage() + "\"}");
            }
        }
    }

    static class CompanyLoginHandler implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            if (ex.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                handleOptions(ex);
                return;
            }
            try {
                String body = readBody(ex);
                Company c = DatabaseManager.checkCompanyLogin(parseField(body, "email"), parseField(body, "password"));
                if (c != null)
                    sendJson(ex, 200, companyJson(c));
                else
                    sendJson(ex, 401, "{\"success\":false,\"message\":\"Invalid credentials\"}");
            } catch (Exception e) {
                sendJson(ex, 500, "{\"success\":false,\"message\":\"" + e.getMessage() + "\"}");
            }
        }
    }

    static class CompanyUpdateHandler implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            if (ex.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                handleOptions(ex);
                return;
            }
            try {
                String body = readBody(ex);
                Company c = new Company();
                c.setId(Integer.parseInt(parseField(body, "id")));
                c.setName(parseField(body, "name"));
                c.setContact(parseField(body, "contact"));
                boolean ok = DatabaseManager.updateCompanyProfile(c);
                sendJson(ex, ok ? 200 : 400, ok ? "{\"success\":true}" : "{\"success\":false}");
            } catch (Exception e) {
                sendJson(ex, 500, "{\"success\":false,\"message\":\"" + e.getMessage() + "\"}");
            }
        }
    }

    static class CompanyJobsHandler implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            if (ex.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                handleOptions(ex);
                return;
            }
            try {
                int companyId = Integer.parseInt(getParam(ex, "companyId"));
                List<Job> jobs = DatabaseManager.getCompanyJobs(companyId);
                StringBuilder sb = new StringBuilder("[");
                for (int i = 0; i < jobs.size(); i++) {
                    sb.append(jobJson(jobs.get(i)));
                    if (i < jobs.size() - 1)
                        sb.append(",");
                }
                sb.append("]");
                sendJson(ex, 200, sb.toString());
            } catch (Exception e) {
                sendJson(ex, 500, "[]");
            }
        }
    }

    static class PostJobHandler implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            if (ex.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                handleOptions(ex);
                return;
            }
            try {
                String body = readBody(ex);
                Job j = new Job();
                j.setTitle(parseField(body, "title"));
                j.setRequiredSkills(parseField(body, "requiredSkills"));
                j.setArea(parseField(body, "area"));
                j.setStipend(Double.parseDouble(parseField(body, "stipend")));
                j.setTimePeriod(parseField(body, "timePeriod"));
                j.setCompanyId(Integer.parseInt(parseField(body, "companyId")));
                boolean ok = DatabaseManager.postJob(j);
                sendJson(ex, ok ? 200 : 400, ok ? "{\"success\":true}" : "{\"success\":false}");
            } catch (Exception e) {
                sendJson(ex, 500, "{\"success\":false,\"message\":\"" + e.getMessage() + "\"}");
            }
        }
    }

    static class EditJobHandler implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            if (ex.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                handleOptions(ex);
                return;
            }
            try {
                String body = readBody(ex);
                Job j = new Job();
                j.setJobId(Integer.parseInt(parseField(body, "jobId")));
                j.setCompanyId(Integer.parseInt(parseField(body, "companyId")));
                j.setTitle(parseField(body, "title"));
                j.setRequiredSkills(parseField(body, "requiredSkills"));
                j.setArea(parseField(body, "area"));
                j.setStipend(Double.parseDouble(parseField(body, "stipend")));
                j.setTimePeriod(parseField(body, "timePeriod"));
                boolean ok = DatabaseManager.updateJob(j);
                sendJson(ex, ok ? 200 : 400, ok ? "{\"success\":true}" : "{\"success\":false}");
            } catch (Exception e) {
                sendJson(ex, 500, "{\"success\":false,\"message\":\"" + e.getMessage() + "\"}");
            }
        }
    }

    static class DeleteJobHandler implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            if (ex.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                handleOptions(ex);
                return;
            }
            try {
                String body = readBody(ex);
                int jobId = Integer.parseInt(parseField(body, "jobId"));
                int companyId = Integer.parseInt(parseField(body, "companyId"));
                boolean ok = DatabaseManager.deleteJob(jobId, companyId);
                sendJson(ex, ok ? 200 : 400, ok ? "{\"success\":true}" : "{\"success\":false}");
            } catch (Exception e) {
                sendJson(ex, 500, "{\"success\":false,\"message\":\"" + e.getMessage() + "\"}");
            }
        }
    }

    static class ApplicantsHandler implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            if (ex.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                handleOptions(ex);
                return;
            }
            try {
                int jobId = Integer.parseInt(getParam(ex, "jobId"));
                List<Candidate> candidates = DatabaseManager.getApplicantsForJob(jobId);
                StringBuilder sb = new StringBuilder("[");
                for (int i = 0; i < candidates.size(); i++) {
                    sb.append(candidateJson(candidates.get(i)));
                    if (i < candidates.size() - 1)
                        sb.append(",");
                }
                sb.append("]");
                sendJson(ex, 200, sb.toString());
            } catch (Exception e) {
                sendJson(ex, 500, "[]");
            }
        }
    }

    // Fetch candidate profile by email (used after Firebase auth)
    static class CandidateProfileByEmailHandler implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            if (ex.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                handleOptions(ex);
                return;
            }
            try {
                String email = getParam(ex, "email");
                if (email == null) {
                    sendJson(ex, 400, "{\"error\":\"email required\"}");
                    return;
                }
                Candidate c = DatabaseManager.getCandidateByEmail(email);
                if (c != null)
                    sendJson(ex, 200, candidateJson(c));
                else
                    sendJson(ex, 404, "{\"error\":\"not found\"}");
            } catch (Exception e) {
                sendJson(ex, 500, "{\"error\":\"" + e.getMessage() + "\"}");
            }
        }
    }

    // Fetch company profile by email (used after Firebase auth)
    static class CompanyProfileByEmailHandler implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            if (ex.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                handleOptions(ex);
                return;
            }
            try {
                String email = getParam(ex, "email");
                if (email == null) {
                    sendJson(ex, 400, "{\"error\":\"email required\"}");
                    return;
                }
                Company c = DatabaseManager.getCompanyByEmail(email);
                if (c != null)
                    sendJson(ex, 200, companyJson(c));
                else
                    sendJson(ex, 404, "{\"error\":\"not found\"}");
            } catch (Exception e) {
                sendJson(ex, 500, "{\"error\":\"" + e.getMessage() + "\"}");
            }
        }
    }

    static class CompanyListHandler implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            if (ex.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                handleOptions(ex);
                return;
            }
            // Return the list of known company codes from companies.json
            try {
                String json = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("companies.json")),
                        StandardCharsets.UTF_8);
                sendJson(ex, 200, json);
            } catch (Exception e) {
                sendJson(ex, 200, "[]");
            }
        }
    }

    // Serve static files from frontend/ folder
    static class StaticFileHandler implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            String path = ex.getRequestURI().getPath();
            if (path.equals("/"))
                path = "/index.html";
            File file = new File("frontend" + path);
            if (!file.exists() || file.isDirectory()) {
                file = new File("frontend/index.html");
            }
            String contentType = "text/html";
            if (path.endsWith(".css"))
                contentType = "text/css";
            else if (path.endsWith(".js"))
                contentType = "application/javascript";
            else if (path.endsWith(".png"))
                contentType = "image/png";
            else if (path.endsWith(".svg"))
                contentType = "image/svg+xml";
            byte[] bytes = java.nio.file.Files.readAllBytes(file.toPath());
            ex.getResponseHeaders().add("Content-Type", contentType);
            ex.sendResponseHeaders(200, bytes.length);
            ex.getResponseBody().write(bytes);
            ex.getResponseBody().close();
        }
    }
}
