<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>DevHub - Our Blog</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/header.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/footer.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/home.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/blog.css"> <%-- NEW: Blog page specific CSS --%>
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css">
</head>
<body>
    <jsp:include page="header.jsp" />

    <main>
        <section id="blog-intro" class="blog-section text-center py-5">
            <div class="container">
                <h1 class="display-4 mb-4">DevHub Blog: Insights & Innovations</h1>
                <p class="lead text-muted">
                    Stay updated with the latest trends, tips, and breakthroughs in smart home technology.
                    Explore our articles and videos to make the most of your connected living.
                </p>
            </div>
        </section>

        <section id="blog-posts" class="py-5">
            <div class="container blog-grid">
                <div class="col-md-6 col-lg-4 d-flex">
                    <div class="card shadow-sm w-100">
                        <div class="embed-responsive embed-responsive-16by9">
                            <iframe class="embed-responsive-item" src="https://www.youtube.com/embed/dQw4w9WgXcQ" allowfullscreen></iframe>
                        </div>
                        <div class="card-body">
                            <h5 class="card-title">Getting Started with Smart Home Automation</h5>
                            <p class="card-text">A comprehensive video guide for beginners. Learn how to set up your first smart devices, connect them to your hub, and create basic automation routines. Simplify your daily life with these easy steps!</p>
                            <a href="https://www.youtube.com/watch?v=dQw4w9WgXcQ" class="btn btn-sm btn-outline-primary" target="_blank">Watch Now</a>
                        </div>
                    </div>
                </div>

                <div class="col-md-6 col-lg-4 d-flex">
                    <div class="card shadow-sm w-100">
                        <img src="<%= request.getContextPath() %>/images/blog_image1.jpg" class="card-img-top" alt="Smart Lighting Tips">
                        <div class="card-body">
                            <h5 class="card-title">5 Creative Ways to Use Smart Lighting</h5>
                            <p class="card-text">Beyond just turning lights on and off, smart lighting offers incredible possibilities. Discover how to enhance your home's ambiance, security, and energy efficiency with these innovative ideas.</p>
                            <a href="#" class="btn btn-sm btn-outline-primary">Read More</a>
                        </div>
                    </div>
                </div>

                <div class="col-md-6 col-lg-4 d-flex">
                    <div class="card shadow-sm w-100">
                        <div class="embed-responsive embed-responsive-16by9">
                            <iframe class="embed-responsive-item" src="https://www.youtube.com/embed/your_video_id_2" allowfullscreen></iframe>
                        </div>
                        <div class="card-body">
                            <h5 class="card-title">Enhancing Home Security with IoT Devices</h5>
                            <p class="card-text">Learn how smart cameras, door sensors, and video doorbells can create a robust security system for your home. Get peace of mind with remote monitoring and instant alerts.</p>
                            <a href="https://www.youtube.com/watch?v=your_video_id_2" class="btn btn-sm btn-outline-primary" target="_blank">Watch Now</a>
                        </div>
                    </div>
                </div>

                <div class="col-md-6 col-lg-4 d-flex">
                    <div class="card shadow-sm w-100">
                        <img src="<%= request.getContextPath() %>/images/blog_image2.jpg" class="card-img-top" alt="Energy Saving Tips">
                        <div class="card-body">
                            <h5 class="card-title">Smart Thermostats: Saving Energy & Money</h5>
                            <p class="card-text">Explore how intelligent thermostats adapt to your habits, optimize heating and cooling, and help you significantly reduce your energy bills. A must-have for every smart home.</p>
                            <a href="#" class="btn btn-sm btn-outline-primary">Read More</a>
                        </div>
                    </div>
                </div>

                <div class="col-md-6 col-lg-4 d-flex">
                    <div class="card shadow-sm w-100">
                        <div class="embed-responsive embed-responsive-16by9">
                            <iframe class="embed-responsive-item" src="https://www.youtube.com/embed/your_video_id_3" allowfullscreen></iframe>
                        </div>
                        <div class="card-body">
                            <h5 class="card-title">Building a Smart Kitchen: Top Gadgets Reviewed</h5>
                            <p class="card-text">From smart ovens to connected coffee makers, transform your kitchen into a culinary tech hub. We review the best smart kitchen appliances that simplify cooking and meal prep.</p>
                            <a href="https://www.youtube.com/watch?v=your_video_id_3" class="btn btn-sm btn-outline-primary" target="_blank">Watch Now</a>
                        </div>
                    </div>
                </div>

                <div class="col-md-6 col-lg-4 d-flex">
                    <div class="card shadow-sm w-100">
                        <img src="<%= request.getContextPath() %>/images/blog_image3.jpg" class="card-img-top" alt="Smart Garden">
                        <div class="card-body">
                            <h5 class="card-title">The Future of Gardening: Smart Sensors & Irrigation</h5>
                            <p class="card-text">Revolutionize your garden with IoT. Learn about smart sensors that monitor soil health and automated irrigation systems that ensure your plants thrive with minimal effort.</p>
                            <a href="#" class="btn btn-sm btn-outline-primary">Read More</a>
                        </div>
                    </div>
                </div>

                <div class="col-md-6 col-lg-4 d-flex">
                    <div class="card shadow-sm w-100">
                        <div class="embed-responsive embed-responsive-16by9">
                            <iframe class="embed-responsive-item" src="https://www.youtube.com/embed/your_video_id_4" allowfullscreen></iframe>
                        </div>
                        <div class="card-body">
                            <h5 class="card-title">Voice Assistants: Your Smart Home's Command Center</h5>
                            <p class="card-text">Unlock the full potential of your smart home with voice commands. This video demonstrates how to integrate various devices with popular voice assistants for seamless control.</p>
                            <a href="https://www.youtube.com/watch?v=your_video_id_4" class="btn btn-sm btn-outline-primary" target="_blank">Watch Now</a>
                        </div>
                    </div>
                </div>

                <div class="col-md-6 col-lg-4 d-flex">
                    <div class="card shadow-sm w-100">
                        <img src="<%= request.getContextPath() %>/images/blog_image4.jpg" class="card-img-top" alt="Smart Health Devices">
                        <div class="card-body">
                            <h5 class="card-title">IoT in Health: Wearables & Smart Monitoring</h5>
                            <p class="card-text">Explore how smart wearables and home health monitors are transforming personal wellness. Track your fitness, sleep, and vital signs with connected devices for a healthier lifestyle.</p>
                            <a href="#" class="btn btn-sm btn-outline-primary">Read More</a>
                        </div>
                    </div>
                </div>
            </div>
        </section>
    </main>

    <jsp:include page="footer.jsp" />
    <script src="<%= request.getContextPath() %>/js/cart.js"></script>
</body>
</html>