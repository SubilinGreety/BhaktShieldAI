import cv2
import numpy as np
from ultralytics import YOLO
from flask import Flask, Response

# --------------------
# 1. Load YOLOv8 model
# --------------------
model = YOLO("yolov8n.pt")  # smallest + fastest
cap = cv2.VideoCapture(0)   # 0 = webcam, or replace with "crowd_demo.mp4"

# --------------------
# 2. Flask setup
# --------------------
app = Flask(__name__)

def generate_frames():
    while True:
        ret, frame = cap.read()
        if not ret:
            break

        # Run YOLO detection
        results = model(frame, verbose=False)

        # Initialize heatmap
        heatmap = np.zeros((frame.shape[0], frame.shape[1]), dtype=np.float32)

        person_count = 0
        for r in results:
            for box in r.boxes:
                cls = int(box.cls[0])
                if cls == 0:  # class 0 = "person"
                    person_count += 1
                    (x1, y1, x2, y2) = box.xyxy[0].cpu().numpy()
                    cx, cy = int((x1 + x2) / 2), int((y1 + y2) / 2)

                    # Increase heatmap intensity around detected person
                    cv2.circle(heatmap, (cx, cy), 40, 1, -1)

                    # Draw bounding box (optional)
                    cv2.rectangle(frame, (int(x1), int(y1)), (int(x2), int(y2)),
                                  (0, 255, 0), 2)

        # Normalize + colorize heatmap
        heatmap = cv2.normalize(heatmap, None, 0, 255, cv2.NORM_MINMAX)
        heatmap = np.uint8(heatmap)
        heatmap = cv2.applyColorMap(heatmap, cv2.COLORMAP_JET)

        # Blend heatmap with original video
        blended = cv2.addWeighted(frame, 0.6, heatmap, 0.4, 0)

        # Show people count on video
        cv2.putText(blended, f"People: {person_count}", (20, 40),
                    cv2.FONT_HERSHEY_SIMPLEX, 1, (0, 0, 255), 2)

        # Encode as JPEG for streaming
        _, buffer = cv2.imencode('.jpg', blended)
        frame_bytes = buffer.tobytes()

        yield (b'--frame\r\n'
               b'Content-Type: image/jpeg\r\n\r\n' + frame_bytes + b'\r\n')

@app.route('/video_feed')
def video_feed():
    return Response(generate_frames(),
                    mimetype='multipart/x-mixed-replace; boundary=frame')

# --------------------
# 3. Run Flask server
# --------------------
if __name__ == "__main__":
    print("🚀 Flask video server running at: http://localhost:5000/video_feed")
    app.run(host="0.0.0.0", port=5000, debug=True, threaded=True)
