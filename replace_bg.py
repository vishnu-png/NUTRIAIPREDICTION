import os

target_dir = r"c:\Users\Vishnu\NUTRIAIPREDICTION\app\src\main\res\layout"
replacement = 'android:background="@drawable/dashboard_bg"'
targets = ['android:background="#F0FDF4"', 'android:background="#F8F9FA"', 'android:background="#F5F3FF"', 'android:background="#FFFFFF"']

for root, dirs, files in os.walk(target_dir):
    for file in files:
        if file.endswith(".xml"):
            path = os.path.join(root, file)
            with open(path, 'r', encoding='utf-8') as f:
                content = f.read()
            
            new_content = content
            for t in targets:
                # We want to replace page backgrounds, but be careful with #FFFFFF used in components.
                # Heuristic: If it's the ROOT element, it likely appears early in the file.
                # But simple string replace is safer for the specific unique colors like F0FDF4/F8F9FA/F5F3FF.
                # For #FFFFFF, we should be careful. 
                # Let's skip #FFFFFF for now to avoid breaking cards/buttons.
                if t == 'android:background="#FFFFFF"':
                    continue
                new_content = new_content.replace(t, replacement)
            
            if new_content != content:
                print(f"Updating {file}")
                with open(path, 'w', encoding='utf-8') as f:
                    f.write(new_content)
