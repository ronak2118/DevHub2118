<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>DevHub - About Us</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/header.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/footer.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/home.css"> <%-- Reusing general styles for sections --%>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/about.css"> <%-- NEW: About page specific CSS --%>
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css">
</head>
<body>
    <jsp:include page="header.jsp" /> <%-- Assuming header.jsp is in the same directory --%>

    <main>
        <section id="about-us-intro" class="about-section text-center py-5">
            <div class="container">
                <h1 class="display-4 mb-4">Our Story at DeviceHub</h1>
                <p class="lead text-muted">
                    Welcome to DevHub, your trusted partner in smart home innovation.
                    We are dedicated to bringing cutting-edge technology to your fingertips,
                    making your life simpler, smarter, and more connected.
                </p>
            </div>
        </section>

        <section id="about-us-details" class="py-5">
            <div class="container about-content-grid">
                <%-- Original intro paragraph (re-integrated as a main point) --%>
                <div class="col-12 mb-5">
                    <div class="card shadow-sm h-100 p-4">
                        <div class="row g-0 align-items-center">
                            <div class="col-md-3 text-center">
                                <img src="<%= request.getContextPath() %>/images/about_iot.jpg" class="img-fluid rounded-circle p-2" alt="DeviceHub Vision" style="width: 150px; height: 150px; object-fit: cover;">
                            </div>
                            <div class="col-md-9">
                                <h5 class="card-title">Our Founding Vision</h5>
                                <p class="card-text">Founded in 2023, our journey began with a simple vision: to make advanced IoT technology accessible and easy to integrate into everyday life. We believe that a truly smart home should be intuitive, efficient, and enhance your comfort and security without complexity.</p>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="col-md-6 d-flex">
                    <div class="card shadow-sm w-100">
                        <div class="row g-0">
                            <div class="col-md-4">
                                <img src="<%= request.getContextPath() %>/images/about_mission.jpg" class="img-fluid rounded-start h-100 object-fit-cover" alt="Our Mission">
                            </div>
                            <div class="col-md-8">
                                <div class="card-body">
                                    <h5 class="card-title">Our Mission</h5>
                                    <p class="card-text">Our mission is to curate and deliver the most innovative and reliable IoT devices, coupled with exceptional service and expert guidance. We aim to simplify the adoption of smart technology, ensuring a smooth and rewarding experience for all our customers.</p>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="col-md-6 d-flex">
                    <div class="card shadow-sm w-100">
                        <div class="row g-0">
                            <div class="col-md-4">
                                <img src="<%= request.getContextPath() %>/images/about_quality.jpg" class="img-fluid rounded-start h-100 object-fit-cover" alt="Quality Assurance">
                            </div>
                            <div class="col-md-8">
                                <div class="card-body">
                                    <h5 class="card-title">Quality Assurance</h5>
                                    <p class="card-text">Every product featured on DevHub undergoes rigorous testing and quality checks. We partner only with trusted brands known for their innovation, durability, and commitment to user privacy and security. Your satisfaction is our priority.</p>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="col-md-6 d-flex">
                    <div class="card shadow-sm w-100">
                        <div class="row g-0">
                            <div class="col-md-4">
                                <img src="<%= request.getContextPath() %>/images/about_support.jpg" class="img-fluid rounded-start h-100 object-fit-cover" alt="Expert Support">
                            </div>
                            <div class="col-md-8">
                                <div class="card-body">
                                    <h5 class="card-title">Expert Support</h5>
                                    <p class="card-text">Our team of dedicated experts is always ready to assist you. From product selection to setup and troubleshooting, we provide comprehensive support to ensure you get the most out of your smart devices. We're here to help every step of the way.</p>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="col-md-6 d-flex">
                    <div class="card shadow-sm w-100">
                        <div class="row g-0">
                            <div class="col-md-4">
                                <img src="<%= request.getContextPath() %>/images/about_innovation.jpg" class="img-fluid rounded-start h-100 object-fit-cover" alt="Innovation Focus">
                            </div>
                            <div class="col-md-8">
                                <div class="card-body">
                                    <h5 class="card-title">Innovation Focus</h5>
                                    <p class="card-text">The world of IoT is constantly evolving, and so are we. We continuously monitor emerging technologies and trends to bring you the latest and most impactful innovations. Stay ahead with DeviceHub's forward-thinking product selection.</p>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="col-md-6 d-flex">
                    <div class="card shadow-sm w-100">
                        <div class="row g-0">
                            <div class="col-md-4">
                                <img src="<%= request.getContextPath() %>/images/about_community.jpg" class="img-fluid rounded-start h-100 object-fit-cover" alt="Community & Learning">
                            </div>
                            <div class="col-md-8">
                                <div class="card-body">
                                    <h5 class="card-title">Community & Learning</h5>
                                    <p class="card-text">DeviceHub is more than just a store; it's a community. We offer resources, guides, and a platform for sharing experiences, helping you learn and grow with your smart home setup. Join our community and connect with fellow enthusiasts.</p>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="col-md-6 d-flex">
                    <div class="card shadow-sm w-100">
                        <div class="row g-0">
                            <div class="col-md-4">
                                <img src="<%= request.getContextPath() %>/images/about_security.jpg" class="img-fluid rounded-start h-100 object-fit-cover" alt="Security & Privacy">
                            </div>
                            <div class="col-md-8">
                                <div class="card-body">
                                    <h5 class="card-title">Security & Privacy</h5>
                                    <p class="card-text">We understand the importance of your data security and privacy in a connected world. DeviceHub only features products and practices that adhere to the highest standards of data protection, ensuring your peace of mind.</p>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="col-md-6 d-flex">
                    <div class="card shadow-sm w-100">
                        <div class="row g-0">
                            <div class="col-md-4">
                                <img src="<%= request.getContextPath() %>/images/about_eco.jpg" class="img-fluid rounded-start h-100 object-fit-cover" alt="Eco-Friendly Solutions">
                            </div>
                            <div class="col-md-8">
                                <div class="card-body">
                                    <h5 class="card-title">Eco-Friendly Solutions</h5>
                                    <p class="card-text">Embrace sustainability with smart devices that help reduce energy consumption and minimize your environmental footprint. DevHub is committed to offering eco-conscious solutions for a greener, smarter future.</p>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="col-md-6 d-flex">
                    <div class="card shadow-sm w-100">
                        <div class="row g-0">
                            <div class="col-md-4">
                                <img src="<%= request.getContextPath() %>/images/about_satisfaction.jpg" class="img-fluid rounded-start h-100 object-fit-cover" alt="Customer Satisfaction">
                            </div>
                            <div class="col-md-8">
                                <div class="card-body">
                                    <h5 class="card-title">Customer Satisfaction</h5>
                                    <p class="card-text">At DevHub, your happiness is our ultimate goal. We are continuously improving our services and product offerings based on your feedback, ensuring a delightful shopping experience from Browse to post-purchase support.</p>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

            </div>
        </section>
    </main>

    <jsp:include page="footer.jsp" /> <%-- Assuming footer.jsp is in the same directory --%>
    <script src="<%= request.getContextPath() %>/js/cart.js"></script>
</body>
</html>