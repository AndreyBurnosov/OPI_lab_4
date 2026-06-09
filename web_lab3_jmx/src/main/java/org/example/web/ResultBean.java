package org.example.web;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.example.jmx.LabJmxRegistry;
import org.example.model.PointResult;
import org.example.model.User;
import org.example.repository.PointResultRepository;
import org.example.repository.UserRepository;
import org.example.service.AreaService;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Named("resultBean")
@SessionScoped
public class ResultBean implements Serializable {

    private final AreaService areaService = new AreaService();
    private final LabJmxRegistry jmxRegistry = LabJmxRegistry.getInstance();

    @Inject
    private PointResultRepository repository;

    @Inject
    private UserRepository userRepository;

    private User currentUser;
    private Long currentUserId;
    private BigDecimal x;
    private BigDecimal y;
    private BigDecimal r = new BigDecimal("2");
    private int pointsBalance = 0;
    private BigDecimal addPoints = BigDecimal.ONE;
    private PointResult latest;
    private List<PointResult> history = new ArrayList<>();

    @PostConstruct
    public void init() {
        loadUser();
        reloadState();
    }

    private void loadUser() {
        FacesContext context = FacesContext.getCurrentInstance();
        Map<String, Object> sessionMap = context.getExternalContext().getSessionMap();
        Object uid = sessionMap.get(UserContextFilter.USER_ID_SESSION_KEY);

        if (uid instanceof Long) {
            currentUserId = (Long) uid;
            currentUser = userRepository.findById(currentUserId);
        } else {
            Object tokenObj = sessionMap.get(UserContextFilter.USER_TOKEN_SESSION_KEY);
            if (tokenObj instanceof String token && !token.isBlank()) {
                User userByToken = userRepository.findByToken(token);
                if (userByToken != null) {
                    currentUser = userByToken;
                    currentUserId = userByToken.getId();
                    sessionMap.put(UserContextFilter.USER_ID_SESSION_KEY, currentUserId);
                }
            }
        }

        if (currentUser != null) {
            sessionMap.put(UserContextFilter.USER_TOKEN_SESSION_KEY, currentUser.getToken());
            sessionMap.put(UserContextFilter.USER_ID_SESSION_KEY, currentUser.getId());
        }
    }

    private boolean ensureUserPresent() {
        if (currentUser == null) {
            loadUser();
        }
        return currentUser != null;
    }

    private void reloadState() {
        if (currentUser != null) {
            pointsBalance = currentUser.getPointsBalance();
            history = new ArrayList<>(repository.findAllOrdered(currentUser.getId()));
            latest = history.isEmpty() ? null : history.get(0);
        }
    }

    public void submit() {
        FacesContext context = FacesContext.getCurrentInstance();
        try {
            if (!ensureUserPresent()) {
                context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Пользователь не определен", null));
                return;
            }
            if (pointsBalance <= 0) {
                context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, "Недостаточно точек. Пополните баланс.", null));
                return;
            }

            notifyIfOutsideDisplayedArea(x, y);

            BigDecimal validatedX = areaService.parseAndValidateX(asString(x));
            BigDecimal validatedY = areaService.parseAndValidateY(asString(y));
            BigDecimal validatedR = areaService.parseAndValidateR(asString(r));

            PointResult result = buildResult(validatedX, validatedY, validatedR);
            repository.save(result);
            jmxRegistry.recordPoint(validatedR, result.isHit());

            history.add(0, result);
            latest = result;
            pointsBalance = Math.max(0, pointsBalance - 1);
            currentUser.setPointsBalance(pointsBalance);
            userRepository.save(currentUser);
            context.getPartialViewContext().getRenderIds().add("appForm:balancePanel");
        } catch (IllegalArgumentException ex) {
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, ex.getMessage(), null));
        } catch (Exception ex) {
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Ошибка при сохранении результата: " + ex.getMessage(), null));
        }
    }

    public void onGraphClick() {
        Map<String, String> params = FacesContext.getCurrentInstance()
                .getExternalContext()
                .getRequestParameterMap();
        String rawX = params.get("graphX");
        String rawY = params.get("graphY");
        try {
            x = new BigDecimal(rawX);
            y = new BigDecimal(rawY);
            submit();
        } catch (NumberFormatException ex) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Не удалось разобрать координаты клика", null));
        }
    }

    public void onRadiusChange() {
        try {
            BigDecimal validatedR = areaService.parseAndValidateR(asString(r));
            jmxRegistry.updateArea(validatedR);
        } catch (IllegalArgumentException ex) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, ex.getMessage(), null));
        }
    }

    public void clearHistory() {
        try {
            if (currentUser == null) {
                return;
            }
            repository.clearAll(currentUser.getId());
            history.clear();
            latest = null;
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "История очищена", null));
        } catch (Exception ex) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Не удалось очистить историю", null));
        }
    }

    private PointResult buildResult(BigDecimal validatedX, BigDecimal validatedY, BigDecimal validatedR) {
        long start = System.nanoTime();
        boolean hit = areaService.isHit(validatedX, validatedY, validatedR);
        long processing = System.nanoTime() - start;
        return new PointResult(validatedX, validatedY, validatedR, hit, processing, LocalDateTime.now(), currentUser != null ? currentUser.getId() : null);
    }

    private void notifyIfOutsideDisplayedArea(BigDecimal candidateX, BigDecimal candidateY) {
        if (candidateX == null || candidateY == null) {
            return;
        }
        if (!isInsideDisplayedArea(candidateX, candidateY)) {
            jmxRegistry.recordOutsideDisplayedArea(candidateX, candidateY);
        }
    }

    private boolean isInsideDisplayedArea(BigDecimal candidateX, BigDecimal candidateY) {
        return candidateX.compareTo(areaService.getMinX()) >= 0
                && candidateX.compareTo(areaService.getMaxX()) <= 0
                && candidateY.compareTo(areaService.getMinY()) >= 0
                && candidateY.compareTo(areaService.getMaxY()) <= 0;
    }

    private String asString(BigDecimal value) {
        return value != null ? value.toPlainString() : null;
    }

    public BigDecimal getX() {
        return x;
    }

    public void setX(BigDecimal x) {
        this.x = x;
    }

    public BigDecimal getY() {
        return y;
    }

    public void setY(BigDecimal y) {
        this.y = y;
    }

    public BigDecimal getR() {
        return r;
    }

    public void setR(BigDecimal r) {
        this.r = r;
    }

    public PointResult getLatest() {
        return latest;
    }

    public List<PointResult> getHistory() {
        return history;
    }

    public List<BigDecimal> getAllowedR() {
        return areaService.getAllowedR();
    }

    public int getPointsBalance() {
        return pointsBalance;
    }

    public BigDecimal getAddPoints() {
        return addPoints;
    }

    public void setAddPoints(BigDecimal addPoints) {
        this.addPoints = addPoints;
    }

    public void topUp() {
        if (addPoints == null) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, "Введите положительное число", null));
            return;
        }
        if (!ensureUserPresent()) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Пользователь не определен", null));
            return;
        }
        int amount = addPoints.intValue();
        if (amount <= 0) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_WARN, "Введите положительное число", null));
            return;
        }
        pointsBalance += amount;
        currentUser.setPointsBalance(pointsBalance);
        userRepository.save(currentUser);
        addPoints = BigDecimal.ONE;
        FacesContext.getCurrentInstance().getPartialViewContext().getRenderIds().add("appForm:balancePanel");
    }

    public BigDecimal getMinX() {
        return areaService.getMinX();
    }

    public BigDecimal getMaxX() {
        return areaService.getMaxX();
    }

    public BigDecimal getMinY() {
        return areaService.getMinY();
    }

    public BigDecimal getMaxY() {
        return areaService.getMaxY();
    }

    public String getPointsJson() {
        StringBuilder builder = new StringBuilder("[");
        for (int i = 0; i < history.size(); i++) {
            PointResult p = history.get(i);
            builder.append("{\"x\":")
                    .append(p.getX())
                    .append(",\"y\":")
                    .append(p.getY())
                    .append(",\"r\":")
                    .append(p.getR())
                    .append(",\"hit\":")
                    .append(p.isHit())
                    .append("}");
            if (i < history.size() - 1) {
                builder.append(",");
            }
        }
        builder.append("]");
        return builder.toString();
    }
}
