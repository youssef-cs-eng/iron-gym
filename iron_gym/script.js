/* IRON GYM - Interactive website */
document.addEventListener("DOMContentLoaded", () => {
    const menuButton = document.getElementById("menu-toggle");
    const navLinks = document.getElementById("nav-links");

    if (menuButton && navLinks) {
        menuButton.addEventListener("click", () => {
            navLinks.classList.toggle("show");
            menuButton.setAttribute("aria-expanded", navLinks.classList.contains("show"));
        });
        navLinks.querySelectorAll("a").forEach(link => {
            link.addEventListener("click", () => navLinks.classList.remove("show"));
        });
    }

    // Bilingual interface: Arabic <-> English. Preference stays on this device.
    const translations = {
        "الرئيسية":"Home", "من نحن":"About", "البرامج والجدول":"Programs & Schedule",
        "حاسبة BMI":"BMI Calculator", "الباقات":"Memberships", "اشترك الآن":"Join Now",
        "أقوى نادي رياضي متكامل":"A complete fitness destination",
        "اصنع نسختك الأقوى معنا":"Build a stronger version of yourself",
        "أحدث الأجهزة الرياضية، مدربون معتمدون، برامج تدريبية وتغذية مبنية على أسس علمية، وبيئة تحفزك للاستمرار.":"Modern equipment, qualified coaches, science-based training and nutrition plans, and an environment that keeps you motivated.",
        "تصفح الباقات":"View Memberships", "استكشف البرامج":"Explore Programs",
        "عضو نشط":"Active Members", "جهاز ومعدة حديثة":"Modern Equipment",
        "مدرب ومختص تغذية":"Coaches & Nutrition Experts", "سنوات خبرة":"Years of Experience",
        "بيئة مصممة لتحقيق النتائج":"An environment built for progress",
        "لتحقيق النتائج":"Built for progress",
        "سواء كان هدفك بناء العضلات، حرق الدهون، رفع اللياقة البدنية، أو التعافي بعد إصابة، نوفر لك خطة واضحة ومتابعة مستمرة.":"Whether you want to build strength, improve fitness, or move better, we provide a clear plan and consistent support.",
        "صالة حديد وأوزان حرة بمواصفات احترافية":"Professional strength and free-weight area",
        "منطقة مخصصة للكارديو واللياقة الوظيفية":"Dedicated cardio and functional training area",
        "متابعة شهرية للقياسات ونسب الدهون والعضلات":"Regular progress and fitness check-ins",
        "اعرف المزيد عنا":"Learn More About Us", "أبرز برامجنا التدريبية":"Featured Training Programs",
        "كمال الأجسام والقوة":"Strength Training", "برامج تضخيم وتقسيم وتطوير القوة العضلية حسب مستواك.":"Strength and muscle-building plans tailored to your level.",
        "تفاصيل البرنامج ←":"Program Details →", "كروس فت ولياقة":"CrossFit & Fitness",
        "تمارين عالية الكثافة لتقوية التحمل العضلي والقلبي والرشاقة.":"Dynamic workouts to develop endurance, fitness, and agility.",
        "حرق الدهون وتنسيق القوام":"Fitness & Conditioning",
        "دمج تمارين المقاومة والكارديو مع نظام غذائي عملي ومستدام.":"A balanced combination of resistance training, cardio, and healthy habits.",
        "ابدأ رحلتك اليوم واحسب احتياجك":"Start Your Journey Today",
        "جرّب حاسبة مؤشر كتلة الجسم والسعرات، أو احجز جلسة تقييم مجانية مع مدربينا.":"Explore the BMI calculator or book an introductory assessment with our team.",
        "احسب BMI الآن":"Try BMI Calculator", "احجز جلسة تقييم":"Book an Assessment",
        "نادي متكامل لبناء القوة واللياقة البدنية.":"A complete club for strength and fitness.",
        "روابط سريعة":"Quick Links", "تواصل معنا":"Contact Us",
        "من نحن":"About Us", "تواصل معنا واشترك":"Contact Us & Join",
        "سجّل بياناتك لحجز اشتراك أو طلب استشارة تدريبية":"Send your details to ask about membership or training.",
        "نموذج الاشتراك والاستفسار":"Membership & Enquiry Form", "الاسم بالكامل":"Full Name",
        "رقم الهاتف":"Phone Number", "البريد الإلكتروني (اختياري)":"Email (Optional)",
        "الباقة المطلوبة":"Membership Plan", "الباقة الشهرية":"Monthly Plan",
        "باقة 3 شهور":"3-Month Plan", "باقة 6 شهور":"6-Month Plan", "الباقة السنوية":"Annual Plan",
        "هدفك الأساسي":"Your Main Goal", "بناء العضلات":"Build Strength", "حرق الدهون":"Improve Fitness",
        "رفع اللياقة":"Improve Endurance", "تأهيل ومرونة":"Mobility & Flexibility",
        "ملاحظات إضافية":"Additional Notes", "إرسال الطلب":"Send Request",
        "معلومات الفرع ومواعيد العمل":"Location & Opening Hours", "العنوان":"Address",
        "شارع المحكمة - مركز الدلنجات - البحيره":"Court Street - El Delengat, Beheira",
        "مواعيد العمل":"Opening Hours", "السبت - الخميس: 08:00 ص - 11:30 م":"Saturday - Thursday: 8:00 AM - 11:30 PM",
        "الجمعة: 02:00 م - 10:00 م":"Friday: 2:00 PM - 10:00 PM",
        "التواصل المباشر":"Contact Details", "الهاتف / واتساب:":"Phone / WhatsApp:",
        "البريد الإلكتروني: iron-gym@gmail.com":"Email: iron-gym@gmail.com",
        "باقات الاشتراك":"Membership Plans", "خطط مرنة تناسب أهدافك وميزانيتك":"Flexible plans for your goals and budget",
        "500":"500", "جنيه / شهر":"EGP / month", "جنيه / 3 شهور":"EGP / 3 months",
        "جنيه / 6 شهور":"EGP / 6 months", "جنيه / سنة":"EGP / year",
        "دخول الجيم طوال الأسبوع":"Gym access all week", "استخدام جميع الأجهزة":"Access to all equipment",
        "تقييم بدني مبدئي":"Initial fitness assessment", "اختر الباقة":"Choose Plan",
        "الأكثر طلباً":"MOST POPULAR", "كل مميزات الباقة الشهرية":"All monthly plan benefits",
        "برنامج تدريبي وغذائي مخصص":"Personalized training and nutrition plan",
        "جلستين تدريب شخصي":"2 personal training sessions", "متابعة قياسات كل شهر":"Monthly progress check-in",
        "كل مميزات باقة 3 شهور":"All 3-month plan benefits", "5 جلسات تدريب شخصي":"5 personal training sessions",
        "تجميد اشتراك لمدة 15 يوم":"15-day membership freeze", "دخول غير محدود + الساونا":"Unlimited access + sauna",
        "متابعة أسبوعية مع مدرب":"Weekly coach check-in", "تجميد اشتراك لمدة شهر":"One-month membership freeze",
        "خصم 20% على التدريب الخاص":"20% off personal training",
        "البرامج التدريبية وجدول الحصص":"Training Programs & Class Schedule",
        "اختر البرنامج الأنسب لهدفك واطّلع على مواعيد الحصص الجماعية":"Choose a program and explore the weekly group schedule",
        "البرامج المتاحة":"Available Programs", "تركيز على زيادة الحجم العضلي وتدرج الأحمال خلال 8 إلى 12 أسبوعاً.":"Build muscle with progressive training over 8 to 12 weeks.",
        "تطوير الأداء في التمارين المركبة مثل السكوات والبنش والديدليفت بأسلوب آمن.":"Improve technique and strength in major compound movements.",
        "تمارين دائرية وكارديو متوازن لرفع الإنفاق الطاقي والحفاظ على الكتلة العضلية.":"Balanced circuit and cardio sessions to support overall fitness.",
        "تمارين متنوعة عالية الشدة تجمع بين الجمباز، رفع الأثقال، والتحمل الهوائي.":"Varied workouts combining bodyweight skills, weights, and endurance.",
        "تحسين صحة القلب والتنفس وزيادة القدرة على بذل مجهود لفترات أطول.":"Improve cardiovascular fitness and stamina.",
        "تمارين إطالة وتقوية العضلات المثبتة لتحسين القوام وتخفيف تيبس المفاصل.":"Mobility and strengthening exercises to support comfortable movement.",
        "جدول الحصص الأسبوعي":"Weekly Class Schedule", "الكل":"All", "السبت":"Saturday",
        "الأحد":"Sunday", "الإثنين":"Monday", "الثلاثاء":"Tuesday", "الأربعاء":"Wednesday",
        "الخميس":"Thursday", "الجمعة":"Friday", "اليوم":"Day", "الحصة":"Class",
        "الوقت":"Time", "المدرب":"Coach", "المستوى":"Level", "جميع المستويات":"All Levels",
        "متوسط - متقدم":"Intermediate - Advanced", "مبتدئ - متوسط":"Beginner - Intermediate",
        "من نحن":"About Us", "تعرف على رؤيتنا، معايير الجودة في النادي، وفريق التدريب":"Our vision, standards, and coaching team",
        "قصتنا ورؤيتنا":"Our Story & Vision",
        "تأسس IRON GYM ليقدم تجربة رياضية مختلفة بعيداً عن العشوائية، حيث يبدأ كل متدرب بتقييم حقيقي وخطة تناسب قدراته ووقته.":"IRON GYM was created to offer a structured fitness experience, starting with an assessment and a plan that suits each member.",
        "نحرص على النظافة المستمرة، صيانة الأجهزة بانتظام، وتوفير أجواء داعمة للمبتدئين والمحترفين على حد سواء.":"We focus on cleanliness, equipment maintenance, and a welcoming environment for every level.",
        "تهوية ممتازة وإضاءة مريحة للتدريب":"Great ventilation and comfortable lighting",
        "غرف تبديل ملابس وخزائن آمنة ودش ساخن":"Changing rooms, secure lockers, and showers",
        "ركن مشروبات رياضية ومكملات أساسية":"Sports drinks and essentials corner",
        "فريق التدريب":"Our Coaching Team", "الأسئلة الشائعة":"Frequently Asked Questions",
        "هل الجيم مناسب للمبتدئين تماماً؟":"Is the gym suitable for complete beginners?",
        "نعم، يحصل كل عضو جديد على جلسة تعريفية وشرح لكيفية استخدام الأجهزة بأمان مع خطة تناسب المبتدئين.":"Yes. New members receive an introduction to the equipment and a plan suited to beginners.",
        "هل يمكن تجميد الاشتراك في حال السفر أو الظروف؟":"Can I freeze my membership?",
        "نعم، تتاح إمكانية تجميد الاشتراك حسب نوع الباقة المختارة من خلال التواصل مع الإدارة.":"Yes. Membership freezes may be available depending on the selected plan.",
        "هل يوجد تدريب شخصي (Personal Training)؟":"Is personal training available?",
        "نعم، تتوفر باقات تدريب خاص فردي أو ثنائي بمتابعة دقيقة وجدول مرن.":"Yes. Individual and partner training options are available.",
        "حاسبة مؤشر كتلة الجسم والسعرات":"BMI & Daily Energy Calculator",
        "اعرف مؤشر كتلة جسمك وتقدير السعرات اليومية لتحديد خطتك":"Estimate your BMI and daily energy needs",
        "النوع":"Gender", "ذكر":"Male", "أنثى":"Female", "العمر (سنة)":"Age (years)",
        "الوزن (كجم)":"Weight (kg)", "الطول (سم)":"Height (cm)", "مستوى النشاط":"Activity Level",
        "قليل الحركة (مكتبي)":"Sedentary", "نشاط خفيف (1 - 3 أيام تمرين)":"Light activity (1-3 days/week)",
        "نشاط متوسط (3 - 5 أيام تمرين)":"Moderate activity (3-5 days/week)",
        "نشاط عالٍ (6 - 7 أيام تمرين)":"High activity (6-7 days/week)",
        "احسب النتيجة":"Calculate", "فئات مؤشر كتلة الجسم":"BMI Categories",
        "الفئة":"Category", "النطاق (BMI)":"BMI Range", "التوجيه العام":"General Guidance",
        "نقص الوزن":"Underweight", "وزن طبيعي":"Healthy range", "زيادة وزن":"Overweight",
        "سمنة":"Obesity", "زيادة السعرات + تمارين مقاومة":"General nutrition and strength guidance",
        "الحفاظ على الوزن وتطوير اللياقة":"Maintain healthy habits and fitness",
        "عجز سعرات معتدل + كارديو ومقاومة":"Balanced nutrition and activity",
        "خطة تغذية وتدريب تدريجية بإشراف":"Gradual plan with qualified guidance",
        "كابتن أحمد نشأت":"Coach Ahmed Nashaat", "مدرب كمال أجسام وقوة":"Strength Coach",
        "خبرة 8 سنوات في بناء الكتلة العضلية وتصحيح الأداء الحركي للتمارين.":"8 years of experience in strength training and movement coaching.",
        "كابتن سامي محمود":"Coach Samy Mahmoud", "أخصائي لياقة وتغذية رياضية":"Fitness & Nutrition Specialist",
        "متخصص في برامج إنقاص الوزن، اللياقة البدنية، وتصميم الأنظمة الغذائية.":"Specializes in fitness planning and practical nutrition guidance.",
        "كابتن يوسف مجدي":"Coach Youssef Magdy", "مدرب كروس فت وتأهيل حركي":"CrossFit & Mobility Coach",
        "يركز على رفع الكفاءة البدنية، المرونة، والعودة الآمنة للتمرين بعد الإصابات.":"Focuses on fitness, mobility, and a gradual return to activity.",
        "كابتن فؤاد محمد":"Coach Fouad Mohamed", "مدرب لياقة بدنية وتحمل":"Fitness & Endurance Coach",
        "متخصص في رفع الكفاءة البدنية، السرعة، والتمارين الوظيفية للمتقدمين والرياضيين.":"Specializes in conditioning, speed, and functional training.",
        "كابتن محمد عبدالرحمن":"Coach Mohamed Abdelrahman", "مدربة لياقة وتنسيق قوام":"Fitness & Conditioning Coach",
        "تركز على تحسين القوام، المرونة، وبرامج اللياقة والحرق بأسلوب آمن ومناسب لكل مستوى.":"Focuses on mobility and fitness programs adapted to different levels.",
        "© 2026 IRON GYM. جميع الحقوق محفوظة.":"© 2026 IRON GYM. All rights reserved.",
        "شوف أجواء":"Experience the", "التحدي":"ENERGY", "مساحة تدريب مجهزة، أجواء محفزة، وخطوات عملية تساعدك تبدأ رحلتك الرياضية بثقة.":"A well-equipped training space, motivating atmosphere, and a practical start to your fitness journey.",
        "اكتشف برامجنا":"Explore Our Programs"
    };

    const langButton = document.getElementById("language-toggle");
    const textNodes = [];
    const walker = document.createTreeWalker(document.body, NodeFilter.SHOW_TEXT, {
        acceptNode(node) {
            if (!node.nodeValue.trim()) return NodeFilter.FILTER_REJECT;
            if (node.parentElement && ["SCRIPT", "STYLE", "NOSCRIPT"].includes(node.parentElement.tagName)) return NodeFilter.FILTER_REJECT;
            return NodeFilter.FILTER_ACCEPT;
        }
    });
    while (walker.nextNode()) {
        const node = walker.currentNode;
        const original = node.nodeValue.trim();
        if (translations[original]) textNodes.push({ node, original });
    }

    function setLanguage(language) {
        const english = language === "en";
        textNodes.forEach(item => {
            item.node.nodeValue = item.node.nodeValue.replace(item.node.nodeValue.trim(), english ? translations[item.original] : item.original);
        });
        document.documentElement.lang = english ? "en" : "ar";
        document.documentElement.dir = english ? "ltr" : "rtl";
        document.body.classList.toggle("english", english);
        if (langButton) {
            langButton.textContent = english ? "عربي" : "EN";
            langButton.setAttribute("aria-label", english ? "Switch to Arabic" : "Switch to English");
        }
        localStorage.setItem("ironGymLanguage", language);
    }

    const savedLanguage = localStorage.getItem("ironGymLanguage") || "ar";
    setLanguage(savedLanguage);
    if (langButton) {
        langButton.addEventListener("click", () => {
            setLanguage(document.documentElement.lang === "ar" ? "en" : "ar");
        });
    }

    // Animated statistics on the home page
    document.querySelectorAll(".stat-number[data-target]").forEach(counter => {
        const target = Number(counter.dataset.target);
        if (!Number.isFinite(target)) return;
        let current = 0;
        const step = Math.max(1, Math.ceil(target / 55));
        const timer = setInterval(() => {
            current = Math.min(target, current + step);
            counter.textContent = current.toLocaleString() + "+";
            if (current >= target) clearInterval(timer);
        }, 24);
    });

    // Weekly schedule filters
    const filterContainer = document.getElementById("schedule-filters");
    if (filterContainer) {
        filterContainer.addEventListener("click", event => {
            const button = event.target.closest("[data-day]");
            if (!button) return;
            filterContainer.querySelectorAll(".filter-btn").forEach(btn => btn.classList.remove("active"));
            button.classList.add("active");
            const day = button.dataset.day;
            document.querySelectorAll("#schedule-body tr").forEach(row => {
                row.hidden = day !== "all" && row.dataset.day !== day;
            });
        });
    }

    // BMI calculator - informational estimate, not a diagnosis
    const bmiForm = document.getElementById("bmi-form");
    if (bmiForm) {
        bmiForm.addEventListener("submit", event => {
            event.preventDefault();
            const weight = Number(document.getElementById("weight").value);
            const heightCm = Number(document.getElementById("height").value);
            const result = document.getElementById("bmi-result");
            if (!(weight > 0 && heightCm > 0)) {
                result.textContent = document.documentElement.lang === "en" ? "Enter a valid weight and height." : "من فضلك أدخل وزنًا وطولًا صحيحين.";
                return;
            }
            const bmi = weight / Math.pow(heightCm / 100, 2);
            const age = Number(document.getElementById("age")?.value || 0);
            if (age > 0 && age < 18) {
                result.innerHTML = document.documentElement.lang === "en"
                    ? `Your BMI estimate: <strong>${bmi.toFixed(1)}</strong><small> For people under 18, BMI is interpreted using age- and sex-specific growth charts. This calculator does not classify teen results.</small>`
                    : `مؤشر كتلة الجسم التقديري: <strong>${bmi.toFixed(1)}</strong><small> لمن هم دون 18 عامًا، يُفسَّر المؤشر باستخدام مخططات نمو تراعي العمر والنوع. هذه الحاسبة لا تصنّف نتائج المراهقين.</small>`;
                return;
            }
            const category = bmi < 18.5 ? "Underweight" : bmi < 25 ? "Healthy range" : bmi < 30 ? "Overweight" : "Obesity";
            const arCategory = bmi < 18.5 ? "نقص وزن" : bmi < 25 ? "ضمن النطاق المرجعي" : bmi < 30 ? "زيادة وزن" : "سمنة";
            result.innerHTML = document.documentElement.lang === "en"
                ? `Your BMI estimate: <strong>${bmi.toFixed(1)}</strong><br><span>${category}</span><small> BMI is a general screening measure and does not assess health on its own.</small>`
                : `مؤشر كتلة الجسم التقديري: <strong>${bmi.toFixed(1)}</strong><br><span>${arCategory}</span><small> المؤشر تقديري ولا يُستخدم وحده لتقييم الصحة.</small>`;
        });
    }

    // FAQ accordion
    document.querySelectorAll(".faq-question").forEach(button => {
        button.setAttribute("aria-expanded", "false");
        if (button.nextElementSibling) button.nextElementSibling.hidden = true;
        button.addEventListener("click", () => {
            const answer = button.nextElementSibling;
            const isOpen = button.getAttribute("aria-expanded") === "true";
            button.setAttribute("aria-expanded", String(!isOpen));
            if (answer) answer.hidden = isOpen;
        });
    });

    // Contact form validation and plan preselection
    const contactForm = document.getElementById("contact-form");
    if (contactForm) {
        const planSelect = document.getElementById("selected-plan");
        const requestedPlan = new URLSearchParams(window.location.search).get("plan");
        if (requestedPlan && planSelect) {
            [...planSelect.options].forEach(option => {
                if (option.value === requestedPlan || option.textContent.trim() === requestedPlan) option.selected = true;
            });
        }
        contactForm.addEventListener("submit", async event => {
            event.preventDefault();
            const feedback = document.getElementById("form-feedback");
            const submitButton = contactForm.querySelector('button[type="submit"]');
            const english = document.documentElement.lang === "en";
            if (!contactForm.reportValidity()) return;
            feedback.classList.remove("error");
            feedback.textContent = english ? "Sending your request..." : "جارٍ إرسال طلبك...";
            submitButton.disabled = true;
            try {
                const response = await fetch("api/register.php", {
                    method: "POST",
                    body: new FormData(contactForm),
                    headers: { "Accept": "application/json" }
                });
                const result = await response.json();
                if (!response.ok || !result.success) throw new Error(result.message || "Request failed");
                feedback.textContent = english
                    ? "Your request was saved successfully. The gym will contact you soon."
                    : "تم تسجيل طلبك بنجاح وحفظ بياناتك. هنتواصل معاك قريبًا.";
                contactForm.reset();
            } catch (error) {
                feedback.textContent = english
                    ? "We couldn't save your request. Please try again or contact the gym by phone."
                    : "حصلت مشكلة أثناء حفظ الطلب. حاول مرة تانية أو تواصل مع الجيم بالتليفون.";
                feedback.classList.add("error");
            } finally {
                submitButton.disabled = false;
            }
        });
    }
});