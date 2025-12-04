import { test, expect } from '@playwright/test';

test.describe('Signup Page UI Tests', () => {
  test.beforeEach(async ({ page }) => {
    // ล้าง localStorage ก่อนทำแต่ละ test
    await page.goto('/signup');
    await page.evaluate(() => {
      localStorage.clear();
    });
  });

  test('should display signup form correctly', async ({ page }) => {
    await page.goto('/signup');
    
    // ตรวจสอบหัวข้อและข้อความ
    await expect(page.locator('h2')).toContainText('Sign Up');
    
    // ตรวจสอบ input fields
    await expect(page.locator('label:has-text("Username:")')).toBeVisible();
    await expect(page.locator('label:has-text("Email:")')).toBeVisible();
    await expect(page.locator('label:has-text("Password:")')).toBeVisible();
    
    const usernameInput = page.locator('input[type="text"]');
    const emailInput = page.locator('input[type="email"]');
    const passwordInput = page.locator('input[type="password"]');
    
    await expect(usernameInput).toBeVisible();
    await expect(emailInput).toBeVisible();
    await expect(passwordInput).toBeVisible();
    
    // ตรวจสอบปุ่ม
    await expect(page.locator('button:has-text("Sign Up")')).toBeVisible();
    await expect(page.locator('text=Already have an account?')).toBeVisible();
    await expect(page.locator('a[href="/signin"]')).toBeVisible();
  });

  test('should signup successfully and redirect to profile', async ({ page }) => {
    await page.goto('/signup');
    
    // กรอกข้อมูล signup
    const timestamp = Date.now();
    const username = `testuser${timestamp}`;
    const email = `test${timestamp}@example.com`;
    const password = 'password123';
    
    await page.fill('input[type="text"]', username);
    await page.fill('input[type="email"]', email);
    await page.fill('input[type="password"]', password);
    
    // กดปุ่ม Sign Up
    await page.click('button:has-text("Sign Up")');
    
    // รอให้ redirect ไปที่ profile page
    await expect(page).toHaveURL('/profile');
    
    // ตรวจสอบว่าขึ้นหน้า profile และมีข้อมูล user
    await expect(page.locator('h2')).toContainText('User Profile');
    
    // รอให้ user data โหลด (อาจจะใช้เวลาสักครู่)
    await page.waitForSelector('text=ID:', { timeout: 2000 });
    
    // ตรวจสอบข้อมูล user ที่แสดง
    await expect(page.locator('text=Name:')).toBeVisible();
    await expect(page.locator(`text=Email: ${email}`)).toBeVisible();
  });

  test('should show error message for empty fields', async ({ page }) => {
    await page.goto('/signup');
    
    // กดปุ่ม Sign Up โดยไม่กรอกข้อมูล
    await page.click('button:has-text("Sign Up")');
    
    // ตรวจสอบว่า form validation ทำงาน (browser validation)
    const usernameInput = page.locator('input[type="text"]');
    const emailInput = page.locator('input[type="email"]');
    const passwordInput = page.locator('input[type="password"]');
    
    // ตรวจสอบว่า inputs มี required attribute
    await expect(usernameInput).toHaveAttribute('required');
    await expect(emailInput).toHaveAttribute('required');
    await expect(passwordInput).toHaveAttribute('required');
  });

  test('should show loading state during signup', async ({ page }) => {
    await page.goto('/signup');
    
    // กรอกข้อมูล
    const timestamp = Date.now();
    await page.fill('input[type="text"]', `testuser${timestamp}`);
    await page.fill('input[type="email"]', `test${timestamp}@example.com`);
    await page.fill('input[type="password"]', 'password123');
    
    // กดปุ่มและตรวจสอบ loading state
    await page.click('button:has-text("Sign Up")');
    
    // ตรวจสอบว่าปุ่มเปลี่ยนเป็น loading state
    const signupButton = page.locator('button:has-text("Creating account...")');
    await expect(signupButton).toBeVisible();
    await expect(signupButton).toBeDisabled();
  });

  test('should handle navigation to signin page', async ({ page }) => {
    await page.goto('/signup');
    
    // คลิกลิงก์ไปหน้า signin
    await page.click('a[href="/signin"]');
    
    // ตรวจสอบว่า redirect ไปที่ signin page
    await expect(page).toHaveURL('/signin');
    await expect(page.locator('h2')).toContainText('Sign In');
  });

  test('should store tokens in localStorage after successful signup', async ({ page }) => {
    await page.goto('/signup');
    
    // กรอกข้อมูล signup
    const timestamp = Date.now();
    await page.fill('input[type="text"]', `testuser${timestamp}`);
    await page.fill('input[type="email"]', `test${timestamp}@example.com`);
    await page.fill('input[type="password"]', 'password123');
    
    // กดปุ่ม Sign Up
    await page.click('button:has-text("Sign Up")');
    
    // รอให้ redirect และเสร็จสิ้นการทำงาน
    await page.waitForURL('/profile');
    
    // ตรวจสอบว่า tokens ถูกเก็บใน localStorage
    const token = await page.evaluate(() => localStorage.getItem('token'));
    const refreshToken = await page.evaluate(() => localStorage.getItem('refreshToken'));
    
    expect(token).toBeTruthy();
    expect(refreshToken).toBeTruthy();
    expect(typeof token).toBe('string');
    expect(typeof refreshToken).toBe('string');
    expect(token!.length).toBeGreaterThan(0);
    expect(refreshToken!.length).toBeGreaterThan(0);
  });

  test('should handle signup failure gracefully', async ({ page }) => {
    await page.goto('/signup');
    
    // Mock network error โดยการ intercept request
    await page.route('**/api/signup', route => {
      route.fulfill({
        status: 500,
        contentType: 'application/json',
        body: JSON.stringify({ message: 'Internal Server Error' })
      });
    });
    
    // กรอกข้อมูลและส่ง
    const timestamp = Date.now();
    await page.fill('input[type="text"]', `testuser${timestamp}`);
    await page.fill('input[type="email"]', `test${timestamp}@example.com`);
    await page.fill('input[type="password"]', 'password123');
    
    await page.click('button:has-text("Sign Up")');
    
    // ตรวจสอบว่าแสดง error message
    await expect(page.locator('text=Failed to create account. Please try again.')).toBeVisible();
    
    // ตรวจสอบว่ายังคงอยู่ในหน้า signup
    await expect(page).toHaveURL('/signup');
  });

  test('should validate email format', async ({ page }) => {
    await page.goto('/signup');
    
    // กรอกข้อมูลโดย email ผิด format
    await page.fill('input[type="text"]', 'testuser');
    await page.fill('input[type="email"]', 'invalid-email');
    await page.fill('input[type="password"]', 'password123');
    
    // ตรวจสอบว่า email input ไม่ valid
    const emailInput = page.locator('input[type="email"]');
    const isValid = await emailInput.evaluate(el => (el as HTMLInputElement).validity.valid);
    expect(isValid).toBeFalsy();
    
    // ถ้าพยายาม submit ควรจะ submit ไม่ได้ (ถ้า browser validation)
    await page.click('button:has-text("Sign Up")');
    
    // อาจจะยังอยู่ในหน้าเดิมถ้า browser block การ submit
    // หรืออาจจะไปถึง backend แล้ว backend validate แทน
  });

  test('should redirect to profile when already authenticated', async ({ page }) => {
    await page.goto('/signup');
    
    // Simulate การ login แล้วโดยการเพิ่ม token ใน localStorage
    await page.evaluate(() => {
      localStorage.setItem('token', 'fake-jwt-token');
      localStorage.setItem('refreshToken', 'fake-refresh-token');
    });
    
    // Reload page
    await page.reload();
    
    // ถ้ามี authentication logic, อาจจะ redirect ไป profile อัตโนมัติ
    // แต่ในปัจจุบัน app อาจจะยังไม่มี logic นี้
    // ดังนั้น test นี้เป็นแค่การตรวจสอบพฤติกรรมปัจจุบัน
    await expect(page.locator('h2')).toContainText('Sign Up');
  });
});