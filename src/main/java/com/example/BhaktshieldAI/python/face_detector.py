import cv2
import os
import requests
from deepface import DeepFace
from flask import Flask, Response

# ---------------------------
# Backend API (Spring Boot)
# ---------------------------
BACKEND_URL = "http://localhost:8080/alerts"

# ---------------------------
# Load known faces
# ---------------------------
KNOWN_FACES_DIR = "faces/known"

print("📂 Loading known faces...")
known_faces = {}
for filename in os.listdir(KNOWN_FACES_DIR):
    if filename.endswith(".jpg") or filename.endswith(".png"):
        name = os.path.splitext(filename)[0]
        path = os.path.join(KNOWN_FACES_DIR, filename)
        known_faces[name] = path
print(f"✅ Loaded {len(known_faces)} faces: {list(known_faces.keys())}")

# ---------------------------
# Flask App for Video Stream
# ---------------------------
app = Flask(__name__)

def generate_frames():
    cap = cv2.VideoCapture(0)  # 0 = webcam, or replace with video file path
    while True:
        ret, frame = cap.read()
        if not ret:
            break

        try:
            # detect faces
            detections = DeepFace.extract_faces(frame, detector_backend="opencv", enforce_detection=False)

            for det in detections:
                area = det["facial_area"]
                x, y, w, h = area["x"], area["y"], area["w"], area["h"]
                face_img = frame[y:y+h, x:x+w]

                best_match = "Criminal"
                for name, img_path in known_faces.items():
                    result = DeepFace.verify(face_img, img_path, enforce_detection=False)
                    if result["verified"]:
                        best_match = name

                        # Send alert to backend
                        alert_type = "MISSING_FOUND" if "missing" in name.lower() else "SUSPICIOUS_BEHAVIOR"
                        alert = {
                            "type": alert_type,
                            "description": f"Detected {alert_type.lower().replace('_',' ')}: {name}",
                            "cameraId": "CAM2"
                        }
                        try:
                            requests.post(BACKEND_URL, json=alert)
                            print(f"🚨 Alert sent: {alert}")
                        except Exception as e:
                            print("❌ Failed to send alert:", e)
                        break

                # Draw detection
                color = (255, 0, 0) if "missing" in best_match.lower() else (0, 0, 255)
                cv2.rectangle(frame, (x, y), (x+w, y+h), color, 2)
                cv2.putText(frame, best_match, (x, y-10),
                            cv2.FONT_HERSHEY_SIMPLEX, 0.9, color, 2)

        except Exception as e:
            print("⚠️ Error in detection:", e)

        # Encode frame for streaming
        ret, buffer = cv2.imencode('.jpg', frame)
        frame = buffer.tobytes()
        yield (b'--frame\r\n'
               b'Content-Type: image/jpeg\r\n\r\n' + frame + b'\r\n')

@app.route('/video_feed')
def video_feed():
    return Response(generate_frames(),
                    mimetype='multipart/x-mixed-replace; boundary=frame')

# ---------------------------
# Run Flask server
# ---------------------------
if __name__ == "__main__":
    print("🚀 Face recognition stream running at: http://localhost:5001/video_feed")
    app.run(host="0.0.0.0", port=5001, debug=False)
