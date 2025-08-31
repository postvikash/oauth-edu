#!/bin/bash
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out private.pem
openssl rsa -in private.pem -pubout -out public.pem
echo "Private key:"
cat private.pem
echo "Public key:"
cat public.pem