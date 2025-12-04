# Playwright E2E Tests

โฟลเดอร์นี้มี E2E tests ที่เขียนด้วย Playwright สำหรับทดสอบการทำงานของ Authentication Flow ในแอปพลิเคชัน

## Test Files

### 1. `signup.spec.ts`
ทดสอบการทำงานของ signup flow ผ่าน UI ในหน้า demo:

**Test Cases:**
- ✅ Should signup successfully and get user data
- ✅ Should show error message for invalid email  
- ✅ Should reset demo correctly
- ✅ Should handle duplicate email signup
- ✅ Should have proper form structure
- ✅ Should show loading state during signup

### 2. `api.spec.ts`
ทดสอบ API endpoints โดยตรง:

**Test Cases:**
- ✅ POST /api/signup - should create user and return tokens
- ✅ GET /api/user - should get current user with valid token
- ✅ GET /api/user - should return 401 without token
- ✅ GET /api/user - should return 401 with invalid token
- ✅ POST /api/signup - should handle validation errors
- ✅ Complete Flow Test - Signup → Get User → Verify Data
- ✅ Multiple Users Test - Different emails should work

## การติดตั้งและการใช้งาน

### 1. ติดตั้ง Playwright
```bash
npm install @playwright/test --save-dev
npm install @types/node --save-dev
npx playwright install
```

### 2. รัน Test

#### รันทุก tests:
```bash
npm run test:e2e
```

#### รัน tests แบบ GUI:
```bash
npm run test:e2e:ui
```

#### รัน tests แบบ debug:
```bash
npm run test:e2e:debug
```

#### รันเฉพาะ test file ที่ต้องการ:
```bash
npx playwright test signup.spec.ts
npx playwright test ui-signup.spec.ts
npx playwright test api.spec.ts
```

#### รันเฉพาะ test case ที่ต้องการ:
```bash
npx playwright test --grep "should signup successfully"
```

### 3. ดูผลลัพธ์

#### HTML Report:
```bash
npx playwright show-report
```

#### Trace Viewer:
```bash
npx playwright show-trace trace.zip
```

## สิ่งที่ต้องเตรียมก่อนรัน Test

1. **Backend Server**: ต้อง start Spring Boot application ที่ port 8080
2. **Frontend Server**: Playwright จะ start React app ที่ port 3000 อัตโนมัติ
3. **Database**: ต้องมี database ที่พร้อมใช้งาน (ถ้ามีการใช้ database)

## โครงสร้างการทำงานของ Tests

### Test Strategy
1. **End-to-End Tests**: ทดสอบ flow ตั้งแต่กรอกข้อมูลใน form จนได้ผลลัพธ์
2. **API Tests**: ทดสอบแต่ละ endpoint โดยตรง
3. **Validation Tests**: ทดสอบกรณีข้อมูลไม่ถูกต้อง
4. **Integration Tests**: ทดสอบการทำงานร่วมกันของหลาย components

### Data Management
- ใช้ `Date.now()` ในการสร้าง unique data สำหรับแต่ละ test
- แต่ละ test ทำงานอย่างอิสระ (isolated)
- ไม่มีการ share data ระหว่าง tests

### Error Handling
- ทดสอบกรณี Invalid email format
- ทดสอบกรณี Duplicate email (ถ้า backend support)
- ทดสอบกรณี Invalid/missing JWT token

## Configuration

### `playwright.config.ts`
- ตั้งค่า baseURL: `http://localhost:3000`
- ตั้งค่า webServer: start React app อัตโนมัติ
- ตั้งค่า browsers: Chromium, Firefox, WebKit
- ตั้งค่า retries สำหรับ CI environment
- ตั้งค่า trace collection สำหรับ debugging

### Environment Variables
- `CI`: สำหรับการรันบน CI environment
- สามารถเพิ่ม environment variables อื่นๆ ตามต้องการ

## Best Practices

1. **Use unique data** - ใช้ timestamp เพื่อให้แน่ใจว่าข้อมูลไม่ซ้ำกัน
2. **Wait for elements** - ใช้ `await expect(element).toBeVisible()` แทนการหน่วงเวลา
3. **Clean up** - ล้าง localStorage และ cookies ก่อนแต่ละ test
4. **Descriptive tests** - ใช้ชื่อ test ที่อธิบายถึงสิ่งที่ทดสอบชัดเจน
5. **Group related tests** - ใช้ `test.describe()` ในการจัดกลุ่ม tests

## Troubleshooting

### Common Issues
1. **Backend not running**: ต้อง start Spring Boot app ก่อน
2. **Port conflicts**: ตรวจสอบว่า ports 3000 และ 8080 ว่าง
3. **Browser not installed**: รัน `npx playwright install` อีกครั้ง
4. **Timeout issues**: ลองเพิ่ม timeout ใน config หรือใช้การรอแบบ proper

### Debugging Tips
1. ใช้ `npx playwright test --debug` สำหรับ debugging step by step
2. ใช้ `page.pause()` ใน test สำหรับ pause การทำงาน
3. ตรวจสอบ trace viewer สำหรับดู network requests และ timeline
4. ใช้ `--headed` flag สำหรับดู browser ทำงานจริง

## Future Enhancements

1. **More comprehensive tests** - เพิ่ม test cases สำหรับ edge cases
2. **Performance tests** - ทดสอบ performance ของ API endpoints
3. **Mobile tests** - เพิ่ม testing สำหรับ mobile viewports
4. **Cross-browser tests** - ทดสอบบน browsers ที่หลากหลายขึ้น
5. **Accessibility tests** - เพิ่ม accessibility testing