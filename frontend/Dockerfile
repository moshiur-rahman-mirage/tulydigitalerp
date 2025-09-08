#FROM nginx:alpine
#COPY out /usr/share/nginx/html
#EXPOSE 80
#CMD ["nginx", "-g", "daemon off;"]


FROM nginx:alpine

# Copy prebuilt frontend files
COPY out/ /usr/share/nginx/html

# Copy Nginx server config
COPY ./nginx/default.conf /etc/nginx/conf.d/default.conf

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]

