FROM jenkins/jenkins:lts-jdk21
USER root
# Docker commands, so Jenkins can build and push images
COPY --from=docker:cli /usr/local/bin/docker /usr/local/bin/docker
COPY --from=docker:cli /usr/local/libexec/docker/cli-plugins /usr/local/libexec/docker/cli-plugins
RUN jenkins-plugin-cli --plugins workflow-aggregator git credentials-binding ssh-agent junit pipeline-stage-view
