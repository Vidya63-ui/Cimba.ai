# Deployment Checklist & Production Guide

## Pre-Deployment Checklist

### Environment Setup
- [ ] Java 17+ installed and configured
- [ ] Maven 3.8+ installed
- [ ] Node.js 16+ and npm 8+ installed
- [ ] Git installed and repository initialized
- [ ] MongoDB Atlas account created and cluster running
- [ ] OpenRouter.ai account created with API key
- [ ] All dependencies listed in pom.xml and package.json

### Code Quality
- [ ] No console.log statements left in production code
- [ ] No hardcoded API keys or credentials
- [ ] All secrets in environment variables
- [ ] Code follows naming conventions
- [ ] Comments added for complex logic
- [ ] Error handling implemented
- [ ] Logging configured appropriately

### Testing
- [ ] Backend builds without errors: `mvn clean package`
- [ ] Frontend builds without errors: `npm run build`
- [ ] All API endpoints tested with cURL
- [ ] Chat functionality tested end-to-end
- [ ] Load testing performed (if applicable)
- [ ] Error scenarios tested
- [ ] Mobile responsiveness verified

### Documentation
- [ ] README.md completed and accurate
- [ ] API documentation complete
- [ ] Setup guide includes troubleshooting
- [ ] Architecture diagrams updated
- [ ] Example API calls provided
- [ ] Deployment instructions clear

## Backend Deployment

### Option 1: Heroku Deployment

```bash
# 1. Install Heroku CLI
# 2. Login to Heroku
heroku login

# 3. Create Heroku app
heroku create your-app-name

# 4. Add environment variables
heroku config:set MONGODB_URI="your_mongodb_uri"
heroku config:set OPENROUTER_API_KEY="your_api_key"

# 5. Deploy
git push heroku main

# 6. View logs
heroku logs --tail
```

### Option 2: AWS Elastic Beanstalk

```bash
# 1. Install AWS CLI and EB CLI
pip install awsebcli

# 2. Initialize EB
eb init -p "Java 17 running on 64bit Amazon Linux 2" smart-chatbot

# 3. Create environment
eb create smart-chatbot-env

# 4. Add environment variables
eb setenv MONGODB_URI="..." OPENROUTER_API_KEY="..."

# 5. Deploy
eb deploy

# 6. Monitor
eb status
eb logs
```

### Option 3: Google Cloud Run

```bash
# 1. Build Docker image
mvn clean package
docker build -t smart-chatbot:latest .

# 2. Push to Google Container Registry
gcloud builds submit --tag gcr.io/PROJECT_ID/smart-chatbot

# 3. Deploy to Cloud Run
gcloud run deploy smart-chatbot \
  --image gcr.io/PROJECT_ID/smart-chatbot \
  --platform managed \
  --region us-central1 \
  --set-env-vars MONGODB_URI="..." \
  --set-env-vars OPENROUTER_API_KEY="..."
```

### Option 4: Docker Compose (Self-hosted)

```bash
# 1. Create docker-compose.yml (provided)
# 2. Set environment variables
export MONGODB_ADMIN_PASSWORD="secure_password"
export OPENROUTER_API_KEY="your_key"

# 3. Start all services
docker-compose up -d

# 4. Monitor
docker-compose logs -f

# 5. Stop
docker-compose down
```

## Frontend Deployment

### Option 1: Vercel

```bash
# 1. Install Vercel CLI
npm install -g vercel

# 2. Login
vercel login

# 3. Deploy
vercel --env VITE_API_URL="https://api.yourdomain.com/api"

# 4. Setup automatic deployments
# Connect GitHub repo in Vercel dashboard
```

### Option 2: Netlify

```bash
# 1. Build project
npm run build

# 2. Install Netlify CLI
npm install -g netlify-cli

# 3. Deploy
netlify deploy --prod --dir dist

# 4. Setup environment variables in Netlify dashboard
# Set VITE_API_URL to production backend URL
```

### Option 3: AWS S3 + CloudFront

```bash
# 1. Build project
npm run build

# 2. Create S3 bucket
aws s3 mb s3://your-chatbot-app

# 3. Upload files
aws s3 sync dist/ s3://your-chatbot-app --delete

# 4. Create CloudFront distribution
# Point to S3 bucket
# Set cache behaviors for index.html

# 5. Configure API proxy
# Add origin for backend API
# Set up behaviors for /api/* paths
```

### Option 4: GitHub Pages

```bash
# 1. Update vite.config.js
export default {
  base: '/smart-chatbot/',
  // ... other config
}

# 2. Build
npm run build

# 3. Deploy to gh-pages branch
npm run deploy

# 4. Enable GitHub Pages in repository settings
```

## Production Configuration

### Backend (application.yml)

```yaml
spring:
  profiles:
    active: prod
  
  data:
    mongodb:
      uri: ${MONGODB_URI}
      auto-index-creation: true

server:
  port: 8080
  ssl:
    enabled: true
    key-store: ${KEYSTORE_PATH}
    key-store-password: ${KEYSTORE_PASSWORD}
    key-store-type: PKCS12

logging:
  level:
    root: WARN
    com.chatbot: INFO
  file:
    name: logs/application.log
    max-size: 10MB
    max-history: 30

management:
  endpoints:
    web:
      exposure:
        include: health,metrics
  endpoint:
    health:
      show-details: when-authorized
```

### Frontend (.env.production)

```
VITE_API_URL=https://api.yourdomain.com/api
VITE_ENVIRONMENT=production
VITE_LOG_LEVEL=error
```

## Monitoring & Logging

### Backend Monitoring

```java
// Add metrics endpoint
// Monitor in Application Performance Management (APM)
// Tools: DataDog, New Relic, Prometheus
```

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,metrics,prometheus
  metrics:
    export:
      prometheus:
        enabled: true
```

### Frontend Monitoring

```javascript
// Add error tracking
// Tools: Sentry, LogRocket, Rollbar

import * as Sentry from "@sentry/react";

Sentry.init({
  dsn: "YOUR_SENTRY_DSN",
  environment: "production",
  tracesSampleRate: 0.1,
});
```

### Log Aggregation

- **Backend**: Send logs to CloudWatch, Stackdriver, ELK
- **Frontend**: Send errors to monitoring service
- **Database**: Enable MongoDB Atlas logging

## Security Hardening

### Backend Security
- [ ] Enable HTTPS/SSL
- [ ] Implement JWT authentication
- [ ] Add rate limiting
- [ ] Validate all inputs
- [ ] Use prepared statements (MongoDB queries)
- [ ] Implement CSRF protection
- [ ] Add security headers
- [ ] Enable CORS restrictions
- [ ] Use environment variables for secrets
- [ ] Regular security updates

### Frontend Security
- [ ] Use HTTPS only
- [ ] Implement Content Security Policy (CSP)
- [ ] Add HSTS headers
- [ ] Protect against XSS attacks
- [ ] Sanitize user inputs
- [ ] Use secure cookies
- [ ] Regular dependency updates
- [ ] Remove source maps in production

### Database Security
- [ ] Enable IP whitelisting
- [ ] Use strong passwords
- [ ] Enable encryption at rest
- [ ] Enable encryption in transit
- [ ] Regular backups
- [ ] Monitor access logs
- [ ] Use role-based access control

## Scaling Considerations

### Horizontal Scaling

```yaml
# Docker Compose with multiple backend instances
services:
  backend1:
    # ... config
  backend2:
    # ... config
  
  load-balancer:
    image: nginx:latest
    ports:
      - "8080:80"
    volumes:
      - ./nginx.conf:/etc/nginx/nginx.conf
```

### Caching Strategy

```javascript
// Frontend: Cache FAQ data
const [faqCache, setFaqCache] = useState(new Map());

// Backend: Implement Redis caching
@Cacheable(value = "faqs")
public List<FAQ> getAllFAQs() { ... }
```

### Database Optimization

- [ ] Create indexes on frequently searched fields
- [ ] Implement connection pooling
- [ ] Archive old conversations
- [ ] Use read replicas for analytics
- [ ] Monitor query performance

## Performance Optimization

### Backend
- [ ] Enable GZIP compression
- [ ] Implement caching
- [ ] Use async processing
- [ ] Optimize database queries
- [ ] Monitor memory usage
- [ ] Configure connection pools

### Frontend
- [ ] Code splitting
- [ ] Lazy loading
- [ ] Image optimization
- [ ] CSS minification
- [ ] JavaScript minification
- [ ] Remove unused dependencies

## Disaster Recovery

### Backup Strategy
- [ ] Daily MongoDB backups
- [ ] Backup retention: 30 days
- [ ] Test restore procedures
- [ ] Document recovery process

### Disaster Recovery Plan
- [ ] Failover procedures
- [ ] RTO (Recovery Time Objective): 1 hour
- [ ] RPO (Recovery Point Objective): 1 hour
- [ ] Contact procedures

## Post-Deployment Checklist

- [ ] Verify backend health check: `GET /api/chat/health`
- [ ] Verify frontend loads without errors
- [ ] Test chat functionality end-to-end
- [ ] Check logs for errors
- [ ] Monitor database connections
- [ ] Verify API rate limiting
- [ ] Test error handling
- [ ] Confirm backups are running
- [ ] Set up monitoring alerts
- [ ] Document deployment details

## Monitoring Dashboard Setup

### Key Metrics to Monitor

**Backend**
- API response times
- Error rate
- Database connection pool
- Requests per second
- Memory usage
- CPU usage

**Frontend**
- Page load time
- Error rate
- User sessions
- Chat message count
- API errors

**Database**
- Connection count
- Query execution time
- Disk usage
- Replication lag

## Incident Response

### If Backend is Down
1. Check MongoDB connection
2. Check OpenRouter API status
3. Review error logs
4. Restart application
5. Escalate if not resolved

### If Frontend is Down
1. Check CDN status
2. Clear browser cache
3. Check API connectivity
4. Review build logs
5. Rollback if needed

### If Database is Down
1. Check MongoDB Atlas status
2. Verify network connectivity
3. Check user permissions
4. Review disk space
5. Contact MongoDB support

## Rollback Procedures

### Backend Rollback
```bash
# Docker
docker-compose down
git checkout previous-version
docker-compose up -d

# Heroku
heroku releases
heroku rollback v10
```

### Frontend Rollback
```bash
# Vercel
vercel rollback

# Netlify
# Revert to previous deployment from dashboard

# S3
aws s3 sync s3://backup-bucket dist/ --delete
aws s3 sync dist/ s3://your-chatbot-app --delete
```

## Documentation Updates

After deployment, update:
- [ ] API endpoint URLs (if changed)
- [ ] Deployment details
- [ ] Access instructions
- [ ] Monitoring dashboard links
- [ ] Incident response contacts
- [ ] Database backup location
- [ ] SSL certificate expiry date

## Sign-Off

- [ ] Development team review completed
- [ ] QA testing passed
- [ ] Security review completed
- [ ] Performance testing passed
- [ ] Documentation reviewed
- [ ] Deployment plan approved
- [ ] Rollback plan documented
- [ ] Team trained on new deployment

---

**Deployment Date**: _______________
**Deployed By**: ___________________
**Approved By**: __________________
**Notes**: __________________________

For issues during deployment, refer to the relevant guide:
- Setup issues: SETUP_GUIDE.md
- API issues: API_DOCUMENTATION.md
- Testing issues: TESTING_GUIDE.md
