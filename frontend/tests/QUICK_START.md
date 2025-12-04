# 🚀 Quick Start Guide for Playwright Tests

## ขั้นตอนการเตรียมการ (Prerequisites)

### 1. ตรวจสอบ Node.js และ npm
```bash
node --version  # ควรเป็น v14+ 
npm --version   # ควรเป็น v6+
```

### 2. ตรวจสอบ Backend Server
ต้องมี Spring Boot application ทำงานอยู่ที่ `http://localhost:8080`
```bash
# ใน project root
mvn spring-boot:run
# หรือ
./gradlew bootRun
```

### 3. ตรวจสอบ Ports ที่ว่าง
- Port 3000: สำหรับ React app (Playwright จะ start ให้)
- Port 8080: สำหรับ Backend API

## 📦 ติดตั้ง Playwright (ครั้งแรกเท่านั้น)

```bash
cd frontend
npm install @playwright/test --save-dev
npm install @types/node --save-dev
npx playwright install
```

## 🎯 รัน Test แบบง่ายๆ

### รันดูผลลัพธ์
```bash
npm run test:e2e
```

### รันแบบดูหน้าจอ (Headed Mode)  
```bash
npx playwright test --headed
```

### รันแบบ GUI Mode
```bash
npm run test:e2e:ui
```

### รันแบบ Debug
```bash
npm run test:e2e:debug
```

## 📋 เลือกรันเฉพาะที่ต้องการ

### รันเฉพาะ Demo Page Tests
```bash
npx playwright test signup.spec.ts
```

### รันเฉพาะ API Tests  
```bash
npx playwright test api.spec.ts
```

### รันเฉพาะ Signup Page Tests
```bash
npx playwright test ui-signup.spec.ts
```

### รันเฉพาะ test case ที่มีคำว่า "successful"
```bash
npx playwright test --grep "successful"
```

## 🔍 ดูผลลัพธ์และ Reports

### HTML Report (อยู่ใน `playwright-report/`)
```bash
npx playwright show-report
```

### ดูผลลัพธ์แบบ Real-time
```bash
npx playwright test --reporter=line
```

### ดู Traces (สำหรับ debug detailed actions)
```bash
# หลังจากรัน test จะมี trace files ใน test-results/
npx playwright show-trace path/to/trace.zip
```

## 🛠️ Troubleshooting พื้นฐาน

### Problem: Backend not running
**Solution:** 
```bash
# ใน terminal อีกอัน
cd /path/to/project/root
mvn spring-boot:run
```

### Problem: Port conflict
**Solution:**
```bash
# ตรวจสอบ port ที่ใช้
lsof -i :3000
lsof -i :8080

# Kill process ถ้าจำเป็น
kill -9 <PID>
```

### Problem: Browser not installed
**Solution:**
```bash
npx playwright install
```

### Problem: Tests failing with timeout
**Solution:** เพิ่ม timeout ใน `playwright.config.ts`
```typescript
use: {
  timeout: 30000, // 30 วินาที
}
```

## 📝 Test Cases หลักๆ ที่มี

### ✅ Demo Page Tests (`signup.spec.ts`)
- Signup flow ผ่านหน้า demo
- แสดงผลลัพธ์พร้อม JSON response
- Test error handling

### ✅ API Tests (`api.spec.ts`)  
- Test `/api/signup` ตรงๆ
- Test `/api/user` พร้อม JWT token
- Test authentication errors

### ✅ UI Tests (`ui-signup.spec.ts`)
- Test signup page UI
- Test form validation
- Test navigation

## 🎯 การเขียน Test ใหม่

### Template สำหรับ Page Test
```typescript
import { test, expect } from '@playwright/test';

test.describe('Your Feature', () => {
  test('should do something', async ({ page }) => {
    await page.goto('/your-page');
    
    // Your test code here
    await expect(page.locator('h1')).toContainText('Expected Text');
  });
});
```

### Template สำหรับ API Test  
```typescript
import { test, expect } from '@playwright/test';

test('API endpoint should work', async ({ request }) => {
  const response = await request.get('http://localhost:8080/api/endpoint');
  
  expect(response.status()).toBe(200);
  const data = await response.json();
  expect(data).toHaveProperty('expectedField');
});
```

## 📚 Tips & Tricks

### 1. ใช้ Unique Data
```typescript
const timestamp = Date.now();
const email = `test${timestamp}@example.com`;
```

### 2. รอ Element อย่างถูกต้อง
```bash
# ❌ อย่าใช้
await page.waitForTimeout(3000);

# ✅ ใช้
await expect(page.locator('button')).toBeVisible();
```

### 3. Debug แบบ Step-by-Step
```bash
npx playwright test --debug
# จะ pause ที่บรรทัดแรกของ test
```

### 4. ดู Network Requests
```typescript
// ใน test
page.on('request', request => console.log(request.url()));
page.on('response', response => console.log(response.status()));
```

## 🌟 Playwright UI Cheatsheet

| Action | Code |
|--------|------|
| Click | `await page.click('button')` |
| Type | `await page.fill('input', 'text')` |
| Get text | `await element.textContent()` |
| Wait for element | `await expect(element).toBeVisible()` |
| Check URL | `await expect(page).toHaveURL('/path')` |
| Screenshot | `await page.screenshot({ path: 'file.png' })` |

---

## ✅ การตรวจสอบว่าใช้งานได้

รันคำสั่งนี้เพื่อตรวจสอบว่าทุกอย่างพร้อม:

```bash
# 1. ตรวจสอบ backend
curl http://localhost:8080/api/signup -X POST -H "Content-Type: application/json" -d '{"username":"test","email":"test@example.com","password":"password123"}'

# 2. รัน test สั้นๆ
npx playwright test --grep "should display" --reporter=list

# 3. ถ้าผ่าน ลองรันทั้งหมด
npm run test:e2e
```

🎉 **Happy Testing!**