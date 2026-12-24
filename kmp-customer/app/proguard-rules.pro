# Keep runtime-visible annotations and signatures used by Kotlin serialization/reflection.
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
# Do not add broad package-wide keep rules: preserve R8 shrinking and obfuscation.
